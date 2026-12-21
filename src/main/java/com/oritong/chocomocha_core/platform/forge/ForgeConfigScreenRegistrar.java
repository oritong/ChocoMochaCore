package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.api.client.ConfigScreenRegistrar;
import net.minecraft.client.gui.screens.Screen;

import java.util.function.Function;

/**
 * Forge 1.20.1 implementation of {@link ConfigScreenRegistrar}.
 */
public final class ForgeConfigScreenRegistrar implements ConfigScreenRegistrar {
    public ForgeConfigScreenRegistrar() {
    }

    @Override
    public void register(String modId, Function<Screen, Screen> screenFactory) {
        ForgeCoreBootstrap.registerConfigScreen(modId, screenFactory);
    }
}
