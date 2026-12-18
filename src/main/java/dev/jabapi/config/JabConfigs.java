package dev.jabapi.config;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Creates per-mod JSON configurations under config/<modid>/.
 */
public final class JabConfigs {

    private final String modId;

    public JabConfigs(String modId) {
        this.modId = Objects.requireNonNull(modId, "modId");

        if (!modId.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid mod ID: " + modId);
        }
    }

    /**
     * Loads a named JSON configuration or creates it from the supplied defaults.
     *
     * The name is a file name without an extension. Path separators are not
     * accepted, so a configuration cannot escape this mod's config directory.
     */
    public <T> JabConfig<T> load(
        String name,
        Class<T> type,
        Supplier<? extends T> defaults
    ) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(defaults, "defaults");

        if (!name.matches("[a-z0-9_-]+")) {
            throw new IllegalArgumentException(
                "Invalid config name '" + name
                    + "'. Use lowercase letters, numbers, '_' or '-'."
            );
        }

        Path file = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(modId)
            .resolve(name + ".json");

        return new JabConfig<>(file, type, defaults);
    }
}
