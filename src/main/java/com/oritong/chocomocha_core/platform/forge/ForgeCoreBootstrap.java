package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.ChocoMochaCore;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Forge 1.20.1 bootstrap helper that binds child mod event buses and containers.
 */
public final class ForgeCoreBootstrap {
    private static final Object BUS_LOCK = new Object();
    private static final Map<String, IEventBus> MOD_BUSES = new ConcurrentHashMap<>();
    private static final Map<String, ModContainer> MOD_CONTAINERS = new ConcurrentHashMap<>();
    private static final Map<String, List<Consumer<IEventBus>>> PENDING_BUS_ACTIONS = new ConcurrentHashMap<>();

    private ForgeCoreBootstrap() {
    }

    public static void initCore(IEventBus coreModBus, ModContainer coreContainer) {
        registerMod(ChocoMochaCore.MOD_ID, coreModBus, coreContainer);
    }

    public static void registerMod(String modId, IEventBus modBus, ModContainer container) {
        Objects.requireNonNull(container, "container must not be null");
        registerMod(modId, modBus);
        MOD_CONTAINERS.put(modId, container);
    }

    public static void registerMod(String modId, IEventBus modBus) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        Objects.requireNonNull(modBus, "modBus must not be null");

        List<Consumer<IEventBus>> pending;
        synchronized (BUS_LOCK) {
            MOD_BUSES.put(modId, modBus);
            pending = PENDING_BUS_ACTIONS.remove(modId);
        }
        if (pending != null) {
            for (Consumer<IEventBus> action : pending) {
                action.accept(modBus);
            }
        }
    }

    /**
     * Runs {@code action} immediately if the mod's event bus is already bound,
     * or queues it to run as soon as {@link #registerMod(String, IEventBus)} is called.
     */
    public static void onModBus(String modId, Consumer<IEventBus> action) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        Objects.requireNonNull(action, "action must not be null");

        IEventBus existing;
        synchronized (BUS_LOCK) {
            existing = MOD_BUSES.get(modId);
            if (existing == null) {
                PENDING_BUS_ACTIONS.computeIfAbsent(modId, ignored -> new ArrayList<>()).add(action);
                return;
            }
        }
        action.accept(existing);
    }

    public static Optional<IEventBus> modBus(String modId) {
        return Optional.ofNullable(MOD_BUSES.get(modId));
    }

    public static Optional<ModContainer> modContainer(String modId) {
        return Optional.ofNullable(MOD_CONTAINERS.get(modId));
    }

    public static void registerConfig(String modId, ModConfig.Type type, IConfigSpec<?> spec) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(spec, "spec must not be null");
        ModContainer container = requireContainer(modId);
        container.addConfig(new ModConfig(type, spec, container));
    }

    public static void registerConfig(String modId, ModConfig.Type type, IConfigSpec<?> spec, String fileName) {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(spec, "spec must not be null");
        Objects.requireNonNull(fileName, "fileName must not be null");
        ModContainer container = requireContainer(modId);
        container.addConfig(new ModConfig(type, spec, container, fileName));
    }

    /**
     * Registers a mod configuration screen factory on the physical client.
     * On dedicated servers this method returns immediately without loading client-only classes.
     */
    public static void registerConfigScreen(String modId, Function<Screen, Screen> screenFactory) {
        requireModId(modId);
        Objects.requireNonNull(screenFactory, "screenFactory must not be null");
        if (FMLLoader.getDist() != Dist.CLIENT) {
            return;
        }
        ModContainer container = requireContainer(modId);
        ForgeClientConfigScreens.register(container, screenFactory);
    }

    static void resetForTests(String modId) {
        synchronized (BUS_LOCK) {
            MOD_BUSES.remove(modId);
            MOD_CONTAINERS.remove(modId);
            PENDING_BUS_ACTIONS.remove(modId);
        }
    }

    private static ModContainer requireContainer(String modId) {
        requireModId(modId);
        return modContainer(modId)
            .or(() -> {
                ModList modList = ModList.get();
                if (modList == null) {
                    return Optional.empty();
                }
                return modList.getModContainerById(modId).map(c -> (ModContainer) c);
            })
            .orElseThrow(() -> new IllegalStateException(
                "No Forge ModContainer bound for mod '" + modId
                    + "'. Call ForgeCoreBootstrap.registerMod(modId, modBus, container) during mod construction."
            ));
    }

    private static void requireModId(String modId) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
    }
}
