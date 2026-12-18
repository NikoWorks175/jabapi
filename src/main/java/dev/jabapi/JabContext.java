package dev.jabapi;

import dev.jabapi.config.JabConfigs;
import dev.jabapi.event.JabEvents;
import dev.jabapi.registry.JabRegistries;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public final class JabContext {

    private final String modId;
    private final Logger logger;

    private final JabEvents events;
    private final JabRegistries registries;
    private final JabConfigs configs;

    JabContext(String modId) {
        this.modId = Objects.requireNonNull(modId);
        this.logger = LoggerFactory.getLogger(modId);

        this.events = new JabEvents();
        this.registries = new JabRegistries(this);
        this.configs = new JabConfigs(modId);
    }

    public String modId() {
        return modId;
    }

    public Logger logger() {
        return logger;
    }

    public Identifier id(String path) {
        Objects.requireNonNull(path, "path");

        if (path.isBlank()) {
            throw new IllegalArgumentException("Path cannot be empty.");
        }

        return Identifier.fromNamespaceAndPath(modId, path);
    }

    public JabEvents events() {
        return events;
    }

    public JabRegistries registries() {
        return registries;
    }

    public JabConfigs configs() {
        return configs;
    }
}
