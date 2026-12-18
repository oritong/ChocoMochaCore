package com.oritong.chocomocha_core.api.network;

/**
 * Callback invoked when a {@link NetworkPacket} is received.
 */
@FunctionalInterface
public interface PacketHandler<T extends NetworkPacket> {
    void handle(T packet, PacketContext context);
}
