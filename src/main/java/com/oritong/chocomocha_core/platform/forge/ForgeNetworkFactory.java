package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.api.network.NetworkChannelFactory;

/**
 * Forge 1.20.1 {@link NetworkChannelFactory} implementation.
 */
public final class ForgeNetworkFactory implements NetworkChannelFactory {
    @Override
    public NetworkChannel create(String modId, String name, String protocolVersion) {
        return new ForgeNetworkChannel(modId, name, protocolVersion);
    }
}
