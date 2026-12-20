package com.oritong.chocomocha_core.api.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChocoNetworkTest {
    @AfterEach
    void tearDown() {
        ChocoNetwork.resetForTests();
    }

    @Test
    void validatesChannelArgumentsAndContext() {
        NetworkChannel stub = new NetworkChannel() {
            @Override
            public <T extends NetworkPacket> void register(
                ResourceLocation typeId,
                Class<T> packetClass,
                Function<FriendlyByteBuf, T> decoder,
                PacketDirection direction,
                PacketHandler<T> handler
            ) {
            }

            @Override
            public <T extends NetworkPacket> void register(
                Class<T> packetClass,
                Function<FriendlyByteBuf, T> decoder,
                PacketDirection direction,
                PacketHandler<T> handler
            ) {
            }

            @Override
            public void sendToServer(NetworkPacket packet) {
            }

            @Override
            public void sendToPlayer(ServerPlayer player, NetworkPacket packet) {
            }

            @Override
            public void sendToTracking(Entity entity, NetworkPacket packet) {
            }

            @Override
            public void sendToAll(NetworkPacket packet) {
            }
        };

        ChocoNetwork.bindFactory((modId, name, protocolVersion) -> {
            assertEquals("demo", modId);
            assertEquals("main", name);
            assertEquals("1", protocolVersion);
            return stub;
        });

        assertSame(stub, ChocoNetwork.createChannel("demo", "main", "1"));
        assertThrows(IllegalArgumentException.class, () -> ChocoNetwork.createChannel("", "main", "1"));

        AtomicBoolean ran = new AtomicBoolean(false);
        PacketContext context = new PacketContext(PacketDirection.PLAY_TO_CLIENT, null, Runnable::run);
        assertTrue(context.isClient());
        assertNull(context.sender());
        context.enqueueWork(() -> ran.set(true));
        assertTrue(ran.get());
    }
}
