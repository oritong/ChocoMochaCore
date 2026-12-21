package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.client.ConfigScreenRegistrar;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Function;

/**
 * NeoForge 1.21.1 implementation of {@link ConfigScreenRegistrar}.
 */
public final class NeoForgeConfigScreenRegistrar implements ConfigScreenRegistrar {
    public NeoForgeConfigScreenRegistrar() {
    }

    @Override
    public void register(String modId, Function<Screen, Screen> screenFactory) {
        NeoForgeCoreBootstrap.registerConfigScreen(modId, screenFactory);
    }
}
