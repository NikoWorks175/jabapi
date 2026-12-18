package dev.jabapi;

import net.fabricmc.api.ModInitializer;

public interface JabMod extends ModInitializer {

    String modId();

    void initialize(JabContext mod);

    @Override
    default void onInitialize() {
        JabContext context = JabApi.create(modId());

        context.logger().info(
            "Initializing {}",
            context.modId()
        );

        initialize(context);
    }
}
