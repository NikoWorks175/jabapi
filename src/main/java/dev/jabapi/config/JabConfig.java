package dev.jabapi.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Loads and saves one typed JSON configuration file.
 *
 * Changes to the returned configuration object are written when save() is
 * called. reload() replaces the current value with the contents of the file.
 */
public final class JabConfig<T> {

    private static final Gson GSON = new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create();

    private final Path file;
    private final Class<T> type;
    private final Supplier<? extends T> defaults;

    private T value;

    JabConfig(
        Path file,
        Class<T> type,
        Supplier<? extends T> defaults
    ) {
        this.file = Objects.requireNonNull(file, "file")
            .toAbsolutePath()
            .normalize();
        this.type = Objects.requireNonNull(type, "type");
        this.defaults = Objects.requireNonNull(defaults, "defaults");

        this.value = readOrCreate();
    }

    /**
     * Returns the current configuration object.
     *
     * Call save() after changing its fields.
     */
    public synchronized T get() {
        return value;
    }

    /**
     * Returns the JSON file used by this configuration.
     */
    public Path file() {
        return file;
    }

    /**
     * Writes the current configuration to disk.
     */
    public synchronized void save() {
        write(value);
    }

    /**
     * Reloads the configuration from disk.
     *
     * If the file does not exist, a new file is created from the default
     * supplier. Invalid JSON is reported and is not silently overwritten.
     */
    public synchronized void reload() {
        value = readOrCreate();
    }

    private T readOrCreate() {
        if (Files.notExists(file)) {
            T defaultValue = createDefaultValue();
            write(defaultValue);
            return defaultValue;
        }

        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            T loaded = GSON.fromJson(reader, type);

            if (loaded == null) {
                throw new JabConfigException(
                    "Configuration file is empty or contains JSON null: " + file
                );
            }

            return loaded;
        } catch (IOException | JsonParseException exception) {
            throw new JabConfigException(
                "Could not read configuration file: " + file,
                exception
            );
        }
    }

    private T createDefaultValue() {
        return Objects.requireNonNull(
            defaults.get(),
            "Default configuration supplier returned null."
        );
    }

    private void write(T config) {
        Objects.requireNonNull(config, "config");

        Path parent = file.getParent();

        if (parent == null) {
            throw new JabConfigException(
                "Configuration file has no parent directory: " + file
            );
        }

        Path temporaryFile = null;

        try {
            Files.createDirectories(parent);

            temporaryFile = Files.createTempFile(
                parent,
                file.getFileName().toString(),
                ".tmp"
            );

            try (Writer writer = Files.newBufferedWriter(
                temporaryFile,
                StandardCharsets.UTF_8
            )) {
                GSON.toJson(config, writer);
            }

            try {
                Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                    temporaryFile,
                    file,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }
        } catch (IOException exception) {
            throw new JabConfigException(
                "Could not save configuration file: " + file,
                exception
            );
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // The original write error, if any, is more useful.
                }
            }
        }
    }
}
