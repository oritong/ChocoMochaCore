package com.oritong.chocomocha_core.api.client;

import net.minecraft.client.gui.screens.Screen;

import java.util.function.Function;

/**
 * Platform bridge for registering mod configuration screens.
 */
public interface ConfigScreenRegistrar {
    void register(String modId, Function<Screen, Screen> screenFactory);
}
