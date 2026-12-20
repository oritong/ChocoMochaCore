package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.api.registry.RegistryEntry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

import java.util.Objects;

/**
 * Forge 1.20.1 {@link RegistryObject}-backed {@link RegistryEntry}.
 */
public final class ForgeRegistryEntry<T> implements RegistryEntry<T> {
    private final RegistryObject<T> handle;

    public ForgeRegistryEntry(RegistryObject<T> handle) {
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
