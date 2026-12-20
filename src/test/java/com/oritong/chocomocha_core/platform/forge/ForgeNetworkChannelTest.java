package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.chocomocha_core.api.network.PacketDirection;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ForgeNetworkChannelTest {
    private static final String TEST_MOD_ID = "demo_net";

    @AfterEach
    void tearDown() {
        ForgeCoreBootstrap.resetForTests(TEST_MOD_ID);
    }

    @Test
    void supportsDeferredBootstrapAndPacketCodecRoundTrip() {
        AtomicInteger callbackCount = new AtomicInteger(0);
        IEventBus fakeBus = (IEventBus) Proxy.newProxyInstance(
            IEventBus.class.getClassLoader(),
            new Class<?>[]{IEventBus.class},
            (proxy, method, args) -> null
        );

        ForgeCoreBootstrap.onModBus(TEST_MOD_ID, bus -> callbackCount.incrementAndGet());
        assertEquals(0, callbackCount.get());

        ForgeCoreBootstrap.registerMod(TEST_MOD_ID, fakeBus);
        assertEquals(1, callbackCount.get());

        ForgeNetworkChannel channel = new ForgeNetworkChannel(TEST_MOD_ID, "test_main", "1");
        ResourceLocation pingId = new ResourceLocation(TEST_MOD_ID, "ping");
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

        ForgeNetworkChannel.ChannelEnvelope outgoing = channel.createEnvelope(
            new PingPacket("mocha"),
            PacketDirection.PLAY_TO_SERVER
        );
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            channel.encodeEnvelope(outgoing, buffer);
            ForgeNetworkChannel.ChannelEnvelope decoded = channel.decodeEnvelope(buffer);
            assertEquals(pingId, decoded.packetId());
            assertEquals(new PingPacket("mocha"), decoded.packet());
        } finally {
            buffer.release();
        }
    }

    private record PingPacket(String message) implements NetworkPacket {
        private static final ResourceLocation ID = new ResourceLocation(TEST_MOD_ID, "ping");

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
