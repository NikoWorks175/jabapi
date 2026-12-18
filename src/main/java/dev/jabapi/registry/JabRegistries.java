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
import java.util.function.BiFunction;
import java.util.function.Function;

public final class JabRegistries {

    private final JabContext context;

    public JabRegistries(JabContext context) {
        this.context = Objects.requireNonNull(context, "context");
    }

    public <T extends Item> T item(
        String path,
        Function<Item.Properties, T> factory
    ) {
        Objects.requireNonNull(factory, "factory");

        ResourceKey<Item> key = ResourceKey.create(
            Registries.ITEM,
            context.id(path)
        );

        Item.Properties properties = new Item.Properties().setId(key);

        T item = Objects.requireNonNull(
            factory.apply(properties),
            "Item factory returned null for '" + path + "'."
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
        Objects.requireNonNull(factory, "factory");

        ResourceKey<Block> key = ResourceKey.create(
            Registries.BLOCK,
            context.id(path)
        );

        BlockBehaviour.Properties properties =
            BlockBehaviour.Properties.of().setId(key);

        T block = Objects.requireNonNull(
            factory.apply(properties),
            "Block factory returned null for '" + path + "'."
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
        Function<BlockBehaviour.Properties, T> blockFactory
    ) {
        return blockWithItem(
            path,
            blockFactory,
            (block, properties) -> new BlockItem(
                block,
                properties.useBlockDescriptionPrefix()
            )
        );
    }

    /**
     * Registers a block and its corresponding item.
     *
     * The item factory receives the registered block and an Item.Properties
     * instance whose registry ID has already been assigned. This allows mods
     * to use custom BlockItem subclasses or configure the block item without
     * repeating registry setup.
     */
    public <T extends Block> RegisteredBlock<T> blockWithItem(
        String path,
        Function<BlockBehaviour.Properties, T> blockFactory,
        BiFunction<T, Item.Properties, ? extends BlockItem> itemFactory
    ) {
        Objects.requireNonNull(blockFactory, "blockFactory");
        Objects.requireNonNull(itemFactory, "itemFactory");

        T block = block(path, blockFactory);

        ResourceKey<Item> itemKey = ResourceKey.create(
            Registries.ITEM,
            context.id(path)
        );

        Item.Properties itemProperties = new Item.Properties().setId(itemKey);

        BlockItem item = Objects.requireNonNull(
            itemFactory.apply(block, itemProperties),
            "Block item factory returned null for '" + path + "'."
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
