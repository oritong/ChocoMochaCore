package com.oritong.chocomocha_core.api.network;

import java.util.Objects;
import java.util.ServiceLoader;

/**
 * Entry point for creating loader-independent network channels.
 */
public final class ChocoNetwork {
    private static volatile NetworkChannelFactory factory;

    private ChocoNetwork() {
    }

    public static void bindFactory(NetworkChannelFactory channelFactory) {
        factory = Objects.requireNonNull(channelFactory, "channelFactory must not be null");
    }

    static void resetForTests() {
        factory = null;
    }

    private static NetworkChannelFactory factory() {
        NetworkChannelFactory current = factory;
        if (current != null) {
            return current;
        }
        synchronized (ChocoNetwork.class) {
            if (factory == null) {
                factory = ServiceLoader.load(NetworkChannelFactory.class, NetworkChannelFactory.class.getClassLoader())
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("No NetworkChannelFactory implementation registered"));
            }
            return factory;
        }
    }

    public static NetworkChannel createChannel(String modId, String name, String protocolVersion) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (protocolVersion == null || protocolVersion.isBlank()) {
            throw new IllegalArgumentException("protocolVersion must not be blank");
        }
        return factory().create(modId, name, protocolVersion);
    }
}
