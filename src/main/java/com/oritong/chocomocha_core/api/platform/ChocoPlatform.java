package com.oritong.chocomocha_core.api.platform;

import java.util.Objects;

/**
 * Global entry point for accessing the active {@link PlatformServices}.
 */
public final class ChocoPlatform {
    private static volatile PlatformServices services;

    private ChocoPlatform() {
    }

    public static void bind(PlatformServices value) {
        Objects.requireNonNull(value, "PlatformServices must not be null");
        synchronized (ChocoPlatform.class) {
            if (services != null) {
                throw new IllegalStateException("Platform already bound");
            }
            services = value;
        }
    }

    public static boolean isBound() {
        return services != null;
    }

    public static PlatformServices services() {
        PlatformServices current = services;
        if (current == null) {
            throw new IllegalStateException("Platform has not been initialized");
        }
        return current;
    }

    static synchronized void resetForTests() {
        services = null;
    }
}
