package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.platform.PlatformServices;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Objects;

/**
 * NeoForge 1.21.1 implementation of {@link PlatformServices}.
 */
public final class NeoForgePlatformServices implements PlatformServices {
    private final ModContainer container;

    public NeoForgePlatformServices(ModContainer container) {
        this.container = Objects.requireNonNull(container, "container must not be null");
    }

    @Override
    public String loaderName() {
        return "NeoForge";
    }

    @Override
    public boolean isClient() {
        return FMLLoader.getDist().isClient();
    }

    @Override
    public boolean isModLoaded(String modId) {
        Objects.requireNonNull(modId, "modId must not be null");
        return ModList.get().isLoaded(modId);
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public Path gameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    public ModContainer container() {
        return container;
    }
}
