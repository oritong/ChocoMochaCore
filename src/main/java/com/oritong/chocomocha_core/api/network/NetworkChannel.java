package com.oritong.chocomocha_core.api.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.function.Function;

/**
 * Loader-independent network channel wrapper.
 */
public interface NetworkChannel {
    <T extends NetworkPacket> void register(
        ResourceLocation typeId,
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    );

    <T extends NetworkPacket> void register(
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    );

    void sendToServer(NetworkPacket packet);

    void sendToPlayer(ServerPlayer player, NetworkPacket packet);

    void sendToTracking(Entity entity, NetworkPacket packet);

    void sendToAll(NetworkPacket packet);
}
