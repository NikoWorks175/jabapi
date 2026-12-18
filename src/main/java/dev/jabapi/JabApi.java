package dev.jabapi;

import java.util.Objects;

public final class JabApi {

    private JabApi() {
    }

    public static JabContext create(String modId) {
        Objects.requireNonNull(modId, "modId");

        if (modId.isBlank() || !modId.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException(
                "Invalid mod ID: " + modId
            );
        }

        return new JabContext(modId);
    }
}
