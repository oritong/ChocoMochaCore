package com.oritong.chocomocha_core.api.client;

import com.oritong.chocomocha_core.api.config.JsonConfig;
import com.oritong.chocomocha_core.api.platform.ChocoPlatform;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.ServiceLoader;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Cross-version entry point for registering mod configuration screens with zero third-party UI dependencies.
 */
public final class ChocoConfigScreens {
    private static volatile ConfigScreenRegistrar registrar;

    private ChocoConfigScreens() {
    }

    public static void bindRegistrar(ConfigScreenRegistrar value) {
        registrar = Objects.requireNonNull(value, "registrar must not be null");
    }

    static void resetForTests() {
        registrar = null;
    }

    /**
     * Registers a custom configuration screen factory for the given mod.
     * Safe to invoke during mod construction on both physical client and dedicated server;
     * on dedicated servers this method is a no-op.
     */
    public static void register(String modId, Function<Screen, Screen> screenFactory) {
        requireModId(modId);
        Objects.requireNonNull(screenFactory, "screenFactory must not be null");
        if (!ChocoPlatform.services().isClient()) {
            return;
        }
        registrar().register(modId, screenFactory);
    }

    /**
     * Registers an auto-generated configuration screen for a {@link JsonConfig}.
     * Safe to invoke during mod construction on both physical client and dedicated server.
     */
    public static <T> void registerJsonConfig(String modId, JsonConfig<T> config, Component title) {
        registerJsonConfig(modId, config, title, null, null);
    }

    /**
     * Registers an auto-generated configuration screen for a {@link JsonConfig}, with optional
     * post-apply callback (for example, sanitization) and default-value supplier.
     * Safe to invoke during mod construction on both physical client and dedicated server.
     */
    public static <T> void registerJsonConfig(
        String modId,
        JsonConfig<T> config,
        Component title,
        @Nullable Runnable afterSave,
        @Nullable Supplier<T> defaultsSupplier
    ) {
        requireModId(modId);
        Objects.requireNonNull(config, "config must not be null");
        Objects.requireNonNull(title, "title must not be null");
        if (!ChocoPlatform.services().isClient()) {
            return;
        }
        JsonConfigScreenClientBridge.register(modId, config, title, afterSave, defaultsSupplier);
    }

    private static ConfigScreenRegistrar registrar() {
        ConfigScreenRegistrar current = registrar;
        if (current != null) {
            return current;
        }
        synchronized (ChocoConfigScreens.class) {
            if (registrar == null) {
                registrar = ServiceLoader.load(ConfigScreenRegistrar.class, ConfigScreenRegistrar.class.getClassLoader())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No ConfigScreenRegistrar implementation registered"));
            }
            return registrar;
        }
    }

    private static String requireModId(String modId) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        return modId;
    }
}
