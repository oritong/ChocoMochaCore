package com.oritong.chocomocha_core.platform.neoforge;

import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

import java.util.function.Function;

/**
 * Physical-client-only bridge for registering NeoForge 1.21.1 config screen extension points.
 */
final class NeoForgeClientConfigScreens {
    private NeoForgeClientConfigScreens() {
    }

    static void register(ModContainer container, Function<Screen, Screen> screenFactory) {
        container.registerExtensionPoint(
            IConfigScreenFactory.class,
            (modContainer, parent) -> screenFactory.apply(parent)
        );
    }
}
