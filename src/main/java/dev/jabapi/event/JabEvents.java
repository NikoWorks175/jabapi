package dev.jabapi.event;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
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
        Objects.requireNonNull(callback, "callback");

        ServerPlayConnectionEvents.JOIN.register(
            (listener, sender, server) ->
                callback.accept(listener.getPlayer(), server)
        );
    }

    public void onPlayerLeave(
        BiConsumer<ServerPlayer, MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback, "callback");

        ServerPlayConnectionEvents.DISCONNECT.register(
            (listener, server) ->
                callback.accept(listener.getPlayer(), server)
        );
    }

    public void onServerTick(
        Consumer<MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback, "callback");

        ServerTickEvents.END_SERVER_TICK.register(
            callback::accept
        );
    }

    /**
     * Called when the server is beginning startup, before it is fully ready.
     */
    public void onServerStarting(
        Consumer<MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback, "callback");

        ServerLifecycleEvents.SERVER_STARTING.register(
            callback::accept
        );
    }

    /**
     * Called after the server has started and its worlds are available.
     */
    public void onServerStarted(
        Consumer<MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback, "callback");

        ServerLifecycleEvents.SERVER_STARTED.register(
            callback::accept
        );
    }

    /**
     * Called while the server is shutting down.
     */
    public void onServerStopping(
        Consumer<MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback, "callback");

        ServerLifecycleEvents.SERVER_STOPPING.register(
            callback::accept
        );
    }

    /**
     * Called after the server has stopped.
     */
    public void onServerStopped(
        Consumer<MinecraftServer> callback
    ) {
        Objects.requireNonNull(callback, "callback");

        ServerLifecycleEvents.SERVER_STOPPED.register(
            callback::accept
        );
    }
}
