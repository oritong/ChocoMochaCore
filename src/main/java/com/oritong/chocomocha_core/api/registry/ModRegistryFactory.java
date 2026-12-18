package com.oritong.chocomocha_core.api.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Factory interface implemented by the active platform layer to back {@link ChocoRegistries}.
 */
public interface ModRegistryFactory {
    ModRegistry<Item> items(String modId);

    ModRegistry<Block> blocks(String modId);

    ModRegistry<BlockEntityType<?>> blockEntities(String modId);

    ModRegistry<CreativeModeTab> creativeTabs(String modId);

    ModRegistry<SoundEvent> sounds(String modId);

    <T> ModRegistry<T> custom(ResourceKey<? extends Registry<T>> registryKey, String modId);
}
