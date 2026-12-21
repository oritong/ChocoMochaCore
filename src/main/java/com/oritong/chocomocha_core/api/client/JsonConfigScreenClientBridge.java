package com.oritong.chocomocha_core.api.client;

import com.oritong.chocomocha_core.api.config.JsonConfig;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Isolated client-only bridge so {@link ChocoConfigScreens#registerJsonConfig}
 * never triggers loading of {@code Screen} or {@link JsonConfigScreen} on dedicated servers.
 */
final class JsonConfigScreenClientBridge {
    private JsonConfigScreenClientBridge() {
    }

    static <T> void register(
        String modId,
        JsonConfig<T> config,
        Component title,
        @Nullable Runnable afterSave,
        @Nullable Supplier<T> defaultsSupplier
    ) {
        ChocoConfigScreens.register(
            modId,
            parent -> new JsonConfigScreen<>(parent, modId, config, title, afterSave, defaultsSupplier)
        );
    }
}
