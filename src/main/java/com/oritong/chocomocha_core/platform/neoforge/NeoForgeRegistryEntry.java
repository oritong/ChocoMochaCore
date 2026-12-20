package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.registry.RegistryEntry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Objects;

/**
 * NeoForge {@link DeferredHolder}-backed {@link RegistryEntry}.
 */
public final class NeoForgeRegistryEntry<R, T extends R> implements RegistryEntry<T> {
    private final DeferredHolder<R, T> handle;

    public NeoForgeRegistryEntry(DeferredHolder<R, T> handle) {
        this.handle = Objects.requireNonNull(handle, "handle must not be null");
    }

    @Override
    public T get() {
        return handle.get();
    }

    @Override
    public ResourceLocation id() {
        return handle.getId();
    }

    @Override
    public ResourceKey<? super T> key() {
        return handle.getKey();
    }
}
