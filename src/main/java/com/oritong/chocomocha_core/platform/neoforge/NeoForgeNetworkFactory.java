package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.api.network.NetworkChannelFactory;

/**
 * NeoForge 1.21.1 {@link NetworkChannelFactory} implementation.
 */
public final class NeoForgeNetworkFactory implements NetworkChannelFactory {
    @Override
    public NetworkChannel create(String modId, String name, String protocolVersion) {
        return new NeoForgeNetworkChannel(modId, name, protocolVersion);
    }
}
