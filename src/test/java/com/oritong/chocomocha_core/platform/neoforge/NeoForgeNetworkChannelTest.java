package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.chocomocha_core.api.network.PacketDirection;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NeoForgeNetworkChannelTest {
    private static final String TEST_MOD_ID = "demo_net";

    @AfterEach
    void tearDown() {
        NeoForgeCoreBootstrap.resetForTests(TEST_MOD_ID);
    }

    @Test
    void defersModBusAttachmentUntilRegisterModIsCalled() {
        AtomicInteger listenersAdded = new AtomicInteger(0);
        IEventBus fakeBus = (IEventBus) Proxy.newProxyInstance(
            IEventBus.class.getClassLoader(),
            new Class<?>[]{IEventBus.class},
            (proxy, method, args) -> {
                if ("addListener".equals(method.getName())) {
                    listenersAdded.incrementAndGet();
                }
                return null;
            }
        );

        // Simulates static field initialization before mod constructor runs
        NeoForgeNetworkChannel channel = new NeoForgeNetworkChannel(TEST_MOD_ID, "main", "1");
        assertEquals(0, listenersAdded.get());

        NeoForgeCoreBootstrap.registerMod(TEST_MOD_ID, fakeBus);
        assertEquals(1, listenersAdded.get());

        ResourceLocation pingId = ResourceLocation.fromNamespaceAndPath(TEST_MOD_ID, "ping");
        channel.register(
            pingId,
            PingPacket.class,
            buf -> new PingPacket(buf.readUtf()),
            PacketDirection.PLAY_TO_SERVER,
            (pkt, ctx) -> {
            }
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> channel.register(pingId, PingPacket.class, buf -> new PingPacket(buf.readUtf()), PacketDirection.PLAY_TO_SERVER, (p, c) -> {})
        );
        assertThrows(
            IllegalStateException.class,
            () -> channel.createEnvelope(new PingPacket("hi"), PacketDirection.PLAY_TO_CLIENT)
        );

        NeoForgeNetworkChannel.ChannelEnvelope outgoing = channel.createEnvelope(
            new PingPacket("mocha"),
            PacketDirection.PLAY_TO_SERVER
        );
        StreamCodec<FriendlyByteBuf, NeoForgeNetworkChannel.ChannelEnvelope> codec = channel.createCodec();
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            codec.encode(buffer, outgoing);
            NeoForgeNetworkChannel.ChannelEnvelope decoded = codec.decode(buffer);
            assertEquals(pingId, decoded.packetId());
            assertEquals(new PingPacket("mocha"), decoded.packet());
        } finally {
            buffer.release();
        }
    }

    private record PingPacket(String message) implements NetworkPacket {
        private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TEST_MOD_ID, "ping");

        @Override
        public ResourceLocation typeId() {
            return ID;
        }

        @Override
        public void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(message);
        }
    }
}
