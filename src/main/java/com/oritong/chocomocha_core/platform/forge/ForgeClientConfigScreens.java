package com.oritong.chocomocha_core.platform.forge;

import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.fml.ModContainer;

import java.util.function.Function;

/**
 * Physical-client-only bridge for registering Forge 1.20.1 config screen extension points.
 */
final class ForgeClientConfigScreens {
    private ForgeClientConfigScreens() {
    }

    static void register(ModContainer container, Function<Screen, Screen> screenFactory) {
        container.registerExtensionPoint(
            ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> screenFactory.apply(parent))
        );
    }
}
