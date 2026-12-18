package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.ChocoMochaCore;
import com.oritong.chocomocha_core.api.network.ChocoNetwork;
import com.oritong.chocomocha_core.api.registry.ChocoRegistries;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Forge bootstrap helper that binds child mod event buses and platform SPIs.
 */
public final class ForgeCoreBootstrap {
    private static final Map<String, IEventBus> MOD_BUSES = new ConcurrentHashMap<>();

    private ForgeCoreBootstrap() {
    }

    public static void initCore(IEventBus coreModBus) {
        registerMod(ChocoMochaCore.MOD_ID, coreModBus);
        ChocoRegistries.bindFactory(new ForgeRegistryFactory());
        ChocoNetwork.bindFactory(new ForgeNetworkFactory());
    }

    public static void registerMod(String modId, IEventBus modBus) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        Objects.requireNonNull(modBus, "modBus must not be null");
        MOD_BUSES.put(modId, modBus);
    }

    public static void registerMod(String modId) {
        registerMod(modId, FMLJavaModLoadingContext.get().getModEventBus());
    }

    public static Optional<IEventBus> modBus(String modId) {
        return Optional.ofNullable(MOD_BUSES.get(modId));
    }

    public static void registerConfig(ModConfig.Type type, ForgeConfigSpec spec) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(spec, "spec must not be null");
        ModLoadingContext.get().registerConfig(type, spec);
    }

    public static void registerConfig(ModConfig.Type type, ForgeConfigSpec spec, String fileName) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(spec, "spec must not be null");
        Objects.requireNonNull(fileName, "fileName must not be null");
        ModLoadingContext.get().registerConfig(type, spec, fileName);
    }
}
