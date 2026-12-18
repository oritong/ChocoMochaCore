package com.oritong.chocomocha_core.api.registry;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * Deferred registry wrapper for a specific mod and registry type.
 */
public interface ModRegistry<T> {
    String modId();

    <I extends T> RegistryEntry<I> register(String name, Supplier<? extends I> factory);

    Collection<RegistryEntry<? extends T>> entries();

    void register();
}
