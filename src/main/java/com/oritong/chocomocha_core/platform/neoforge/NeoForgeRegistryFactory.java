package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.registry.ModRegistry;
import com.oritong.chocomocha_core.api.registry.ModRegistryFactory;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * NeoForge 1.21.1 {@link ModRegistryFactory} implementation.
 */
public final class NeoForgeRegistryFactory implements ModRegistryFactory {
    @Override
    public ModRegistry<Item> items(String modId) {
        return new NeoForgeModRegistry<>(modId, Registries.ITEM);
    }

    @Override
    public ModRegistry<Block> blocks(String modId) {
        return new NeoForgeModRegistry<>(modId, Registries.BLOCK);
    }

    @Override
    public ModRegistry<BlockEntityType<?>> blockEntities(String modId) {
        return new NeoForgeModRegistry<>(modId, Registries.BLOCK_ENTITY_TYPE);
    }

    @Override
    public ModRegistry<CreativeModeTab> creativeTabs(String modId) {
        return new NeoForgeModRegistry<>(modId, Registries.CREATIVE_MODE_TAB);
    }

    @Override
    public ModRegistry<SoundEvent> sounds(String modId) {
        return new NeoForgeModRegistry<>(modId, Registries.SOUND_EVENT);
    }

    @Override
    public <T> ModRegistry<T> custom(ResourceKey<? extends Registry<T>> registryKey, String modId) {
        return new NeoForgeModRegistry<>(modId, registryKey);
    }
}
