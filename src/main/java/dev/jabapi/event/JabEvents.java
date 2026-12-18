package dev.jabapi.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class JabEvents {

    public void onPlayerJoin(
        BiConsumer<ServerPlayer, MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback);

        ServerPlayConnectionEvents.JOIN.register(
            (listener, sender, server) ->
                callback.accept(listener.getPlayer(), server)
        );
    }

    public void onPlayerLeave(
        BiConsumer<ServerPlayer, MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback);

        ServerPlayConnectionEvents.DISCONNECT.register(
            (listener, server) ->
                callback.accept(listener.getPlayer(), server)
        );
    }

    public void onServerTick(
        Consumer<MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback);

        ServerTickEvents.END_SERVER_TICK.register(
            callback::accept
        );
    }
}
