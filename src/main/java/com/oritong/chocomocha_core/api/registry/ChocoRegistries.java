package com.oritong.chocomocha_core.api.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Objects;
import java.util.ServiceLoader;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Loader-independent entry points for creating mod registries and paired block/item entries.
 */
public final class ChocoRegistries {
    private static volatile ModRegistryFactory factory;

    private ChocoRegistries() {
    }

    public static void bindFactory(ModRegistryFactory registryFactory) {
        factory = Objects.requireNonNull(registryFactory, "registryFactory must not be null");
    }

    static void resetForTests() {
        factory = null;
    }

    private static ModRegistryFactory factory() {
        ModRegistryFactory current = factory;
        if (current != null) {
            return current;
        }
        synchronized (ChocoRegistries.class) {
            if (factory == null) {
                factory = ServiceLoader.load(ModRegistryFactory.class, ModRegistryFactory.class.getClassLoader())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No ModRegistryFactory implementation registered"));
            }
            return factory;
        }
    }

    public static ModRegistry<Item> items(String modId) {
        return factory().items(requireModId(modId));
    }

    public static ModRegistry<Block> blocks(String modId) {
        return factory().blocks(requireModId(modId));
    }

    public static ModRegistry<BlockEntityType<?>> blockEntities(String modId) {
        return factory().blockEntities(requireModId(modId));
    }

    public static ModRegistry<CreativeModeTab> creativeTabs(String modId) {
        return factory().creativeTabs(requireModId(modId));
    }

    public static ModRegistry<SoundEvent> sounds(String modId) {
        return factory().sounds(requireModId(modId));
    }

    public static <T> ModRegistry<T> of(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        Objects.requireNonNull(registryKey, "registryKey must not be null");
        return factory().custom(registryKey, requireModId(modId));
    }

    public static <B extends Block> RegistryEntry<B> registerBlockWithItem(
        ModRegistry<Block> blocks,
        ModRegistry<Item> items,
        String name,
        Supplier<B> blockFactory,
        Function<B, Item> itemFactory
    ) {
        Objects.requireNonNull(blocks, "blocks must not be null");
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(blockFactory, "blockFactory must not be null");
        Objects.requireNonNull(itemFactory, "itemFactory must not be null");

        RegistryEntry<B> blockEntry = blocks.register(name, blockFactory);
        items.register(name, () -> itemFactory.apply(blockEntry.get()));
        return blockEntry;
    }

    public static <B extends Block> RegistryEntry<B> registerBlockWithItem(
        ModRegistry<Block> blocks,
        ModRegistry<Item> items,
        String name,
        Supplier<B> blockFactory
    ) {
        return registerBlockWithItem(
            blocks,
            items,
            name,
            blockFactory,
            block -> new BlockItem(block, new Item.Properties())
        );
    }

    private static String requireModId(String modId) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        return modId;
    }
}
