package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.registry.ModRegistry;
import com.oritong.chocomocha_core.api.registry.RegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * NeoForge {@link DeferredRegister}-backed {@link ModRegistry}.
 */
public final class NeoForgeModRegistry<T> implements ModRegistry<T> {
    private final String modId;
    private final DeferredRegister<T> deferredRegister;
    private final List<RegistryEntry<? extends T>> entries = new CopyOnWriteArrayList<>();
    private final AtomicBoolean registered = new AtomicBoolean(false);

    public NeoForgeModRegistry(String modId, ResourceKey<? extends Registry<T>> registryKey) {
        this.modId = Objects.requireNonNull(modId, "modId must not be null");
        this.deferredRegister = DeferredRegister.create(
            Objects.requireNonNull(registryKey, "registryKey must not be null"),
            modId
        );
    }

    @Override
    public String modId() {
        return modId;
    }

    @Override
    public <I extends T> RegistryEntry<I> register(String name, Supplier<? extends I> factory) {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(factory, "factory must not be null");
        DeferredHolder<T, I> holder = deferredRegister.register(name, factory);
        RegistryEntry<I> entry = new NeoForgeRegistryEntry<>(holder);
        entries.add(entry);
        return entry;
    }

    @Override
    public Collection<RegistryEntry<? extends T>> entries() {
        return Collections.unmodifiableList(entries);
    }

    @Override
    public void register() {
        if (!registered.compareAndSet(false, true)) {
            return;
        }
        IEventBus modBus = NeoForgeCoreBootstrap.modBus(modId).orElse(null);
        if (modBus == null) {
            registered.set(false);
            throw new IllegalStateException(
                "No NeoForge mod event bus bound for mod '" + modId
                    + "'. Call NeoForgeCoreBootstrap.registerMod(modId, modBus, container) during mod construction."
            );
        }
        deferredRegister.register(modBus);
    }
}
