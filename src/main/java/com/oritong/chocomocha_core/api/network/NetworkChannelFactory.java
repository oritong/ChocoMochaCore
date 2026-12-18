package com.oritong.chocomocha_core.api.network;

/**
 * Factory interface implemented by the active platform layer to back {@link ChocoNetwork}.
 */
public interface NetworkChannelFactory {
    NetworkChannel create(String modId, String name, String protocolVersion);
}
