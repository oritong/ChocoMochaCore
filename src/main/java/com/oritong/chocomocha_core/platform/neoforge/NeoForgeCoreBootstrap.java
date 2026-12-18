package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.ChocoMochaCore;
import com.oritong.chocomocha_core.api.network.ChocoNetwork;
import com.oritong.chocomocha_core.api.registry.ChocoRegistries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.IConfigSpec;
import net.neoforged.fml.config.ModConfig;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * NeoForge bootstrap helper that binds child mod event buses, containers, and platform factories.
 */
public final class NeoForgeCoreBootstrap {
    private static final Map<String, IEventBus> MOD_BUSES = new ConcurrentHashMap<>();
    private static final Map<String, ModContainer> MOD_CONTAINERS = new ConcurrentHashMap<>();

    private NeoForgeCoreBootstrap() {
    }

    public static void initCore(IEventBus coreModBus, ModContainer coreContainer) {
        registerMod(ChocoMochaCore.MOD_ID, coreModBus, coreContainer);
        ChocoRegistries.bindFactory(new NeoForgeRegistryFactory());
        ChocoNetwork.bindFactory(new NeoForgeNetworkFactory());
    }

    public static void registerMod(String modId, IEventBus modBus, ModContainer container) {
        registerMod(modId, modBus);
        Objects.requireNonNull(container, "container must not be null");
        MOD_CONTAINERS.put(modId, container);
    }

    public static void registerMod(String modId, IEventBus modBus) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        Objects.requireNonNull(modBus, "modBus must not be null");
        MOD_BUSES.put(modId, modBus);
    }

    public static Optional<IEventBus> modBus(String modId) {
        return Optional.ofNullable(MOD_BUSES.get(modId));
    }

    public static Optional<ModContainer> modContainer(String modId) {
        return Optional.ofNullable(MOD_CONTAINERS.get(modId));
    }

    public static void registerConfig(String modId, ModConfig.Type type, IConfigSpec spec) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(spec, "spec must not be null");
        ModContainer container = requireContainer(modId);
        container.registerConfig(type, spec);
    }

    public static void registerConfig(String modId, ModConfig.Type type, IConfigSpec spec, String fileName) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(spec, "spec must not be null");
        Objects.requireNonNull(fileName, "fileName must not be null");
        ModContainer container = requireContainer(modId);
        container.registerConfig(type, spec, fileName);
    }

    private static ModContainer requireContainer(String modId) {
        return modContainer(modId).orElseThrow(() -> new IllegalStateException(
            "No NeoForge ModContainer bound for mod '" + modId
                + "'. Call NeoForgeCoreBootstrap.registerMod(modId, modBus, container) during mod construction."
        ));
    }
}
