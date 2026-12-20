package com.oritong.chocomocha_core.api.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Loader-independent handle to a registered game object.
 */
public interface RegistryEntry<T> extends Supplier<T> {
    ResourceLocation id();

    ResourceKey<? super T> key();
}
