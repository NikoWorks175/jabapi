package dev.jabapi.registry;

import dev.jabapi.JabContext;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;

import net.minecraft.resources.ResourceKey;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.Objects;
import java.util.function.Function;

public final class JabRegistries {

    private final JabContext context;

    public JabRegistries(JabContext context) {
        this.context = Objects.requireNonNull(context);
    }

    public <T extends Item> T item(
        String path,
        Function<Item.Properties, T> factory
    ) {
        Objects.requireNonNull(factory);

        ResourceKey<Item> key = ResourceKey.create(
            Registries.ITEM,
            context.id(path)
        );

        T item = factory.apply(
            new Item.Properties().setId(key)
        );

        Registry.register(
            BuiltInRegistries.ITEM,
            key,
            item
        );

        return item;
    }

    public <T extends Block> T block(
        String path,
        Function<BlockBehaviour.Properties, T> factory
    ) {
        Objects.requireNonNull(factory);

        ResourceKey<Block> key = ResourceKey.create(
            Registries.BLOCK,
            context.id(path)
        );

        T block = factory.apply(
            BlockBehaviour.Properties.of().setId(key)
        );

        Registry.register(
            BuiltInRegistries.BLOCK,
            key,
            block
        );

        return block;
    }

    public <T extends Block> RegisteredBlock<T> blockWithItem(
        String path,
        Function<BlockBehaviour.Properties, T> factory
    ) {
        T block = block(path, factory);

        ResourceKey<Item> itemKey = ResourceKey.create(
            Registries.ITEM,
            context.id(path)
        );

        BlockItem item = new BlockItem(
            block,
            new Item.Properties()
                .setId(itemKey)
                .useBlockDescriptionPrefix()
        );

        Registry.register(
            BuiltInRegistries.ITEM,
            itemKey,
            item
        );

        return new RegisteredBlock<>(block, item);
    }

    public record RegisteredBlock<T extends Block>(
        T block,
        BlockItem item
    ) {
    }
}
