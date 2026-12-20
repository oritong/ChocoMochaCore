package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.api.platform.PlatformServices;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Forge 1.20.1 implementation of {@link PlatformServices}.
 */
public final class ForgePlatformServices implements PlatformServices {
    public ForgePlatformServices() {
    }

    @Override
    public String loaderName() {
        return "Forge";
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
}
