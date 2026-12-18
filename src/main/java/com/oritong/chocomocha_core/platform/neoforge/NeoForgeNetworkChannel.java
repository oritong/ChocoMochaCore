package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.ChocoMochaCore;
import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.chocomocha_core.api.network.PacketContext;
import com.oritong.chocomocha_core.api.network.PacketDirection;
import com.oritong.chocomocha_core.api.network.PacketHandler;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * NeoForge 1.21.1 {@link CustomPacketPayload}-backed {@link NetworkChannel}.
 */
public final class NeoForgeNetworkChannel implements NetworkChannel {
    private final CustomPacketPayload.Type<ChannelEnvelope> payloadType;
    private final String protocolVersion;
    private final AtomicInteger nextPacketId = new AtomicInteger(0);
    private final Map<Class<? extends NetworkPacket>, RegisteredPacket<?>> byClass = new ConcurrentHashMap<>();
    private final Map<Integer, RegisteredPacket<?>> byId = new ConcurrentHashMap<>();

    public NeoForgeNetworkChannel(String modId, String name, String protocolVersion) {
        this.payloadType = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(modId, name));
        this.protocolVersion = Objects.requireNonNull(protocolVersion, "protocolVersion must not be null");

        IEventBus modBus = NeoForgeCoreBootstrap.modBus(modId).orElseThrow(() -> new IllegalStateException(
            "No NeoForge mod event bus bound for mod '" + modId
                + "'. Call NeoForgeCoreBootstrap.registerMod(modId, modBus, container) before creating a NetworkChannel."
        ));
        modBus.addListener(this::onRegisterPayloadHandlers);
    }

    private void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(protocolVersion);
        StreamCodec<FriendlyByteBuf, ChannelEnvelope> codec = StreamCodec.of(
            (buf, envelope) -> {
                buf.writeVarInt(envelope.packetId());
                buf.writeByteArray(envelope.data());
            },
            buf -> new ChannelEnvelope(payloadType, buf.readVarInt(), buf.readByteArray())
        );
        registrar.playBidirectional(payloadType, codec, this::handleEnvelope);
    }

    @Override
    public <T extends NetworkPacket> void register(
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    ) {
        Objects.requireNonNull(packetClass, "packetClass must not be null");
        Objects.requireNonNull(decoder, "decoder must not be null");
        Objects.requireNonNull(direction, "direction must not be null");
        Objects.requireNonNull(handler, "handler must not be null");

        int id = nextPacketId.getAndIncrement();
        RegisteredPacket<T> registration = new RegisteredPacket<>(id, packetClass, decoder, direction, handler);
        if (byClass.putIfAbsent(packetClass, registration) != null) {
            throw new IllegalArgumentException("Packet class already registered on channel: " + packetClass.getName());
        }
        byId.put(id, registration);
    }

    @Override
    public void sendToServer(NetworkPacket packet) {
        PacketDistributor.sendToServer(encodeEnvelope(packet, PacketDirection.PLAY_TO_SERVER));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, NetworkPacket packet) {
        Objects.requireNonNull(player, "player must not be null");
        PacketDistributor.sendToPlayer(player, encodeEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToTracking(Entity entity, NetworkPacket packet) {
        Objects.requireNonNull(entity, "entity must not be null");
        PacketDistributor.sendToPlayersTrackingEntity(entity, encodeEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToAll(NetworkPacket packet) {
        PacketDistributor.sendToAllPlayers(encodeEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    private ChannelEnvelope encodeEnvelope(NetworkPacket packet, PacketDirection targetDirection) {
        Objects.requireNonNull(packet, "packet must not be null");
        RegisteredPacket<?> registration = byClass.get(packet.getClass());
        if (registration == null) {
            throw new IllegalArgumentException("Unregistered packet class: " + packet.getClass().getName());
        }
        if (registration.direction() != PacketDirection.PLAY_BIDIRECTIONAL
            && registration.direction() != targetDirection) {
            throw new IllegalStateException(
                "Packet " + packet.getClass().getName() + " is registered for " + registration.direction()
                    + " and cannot be sent as " + targetDirection
            );
        }

        ByteBuf raw = Unpooled.buffer();
        try {
            FriendlyByteBuf buf = new FriendlyByteBuf(raw);
            packet.encode(buf);
            byte[] bytes = new byte[raw.readableBytes()];
            raw.readBytes(bytes);
            return new ChannelEnvelope(payloadType, registration.id(), bytes);
        } finally {
            raw.release();
        }
    }

    private void handleEnvelope(ChannelEnvelope envelope, IPayloadContext context) {
        RegisteredPacket<?> registration = byId.get(envelope.packetId());
        if (registration == null) {
            ChocoMochaCore.LOGGER.warn("Received unknown packet id {} on channel {}", envelope.packetId(), payloadType.id());
            return;
        }

        PacketDirection receptionDirection = context.flow() == PacketFlow.CLIENTBOUND
            ? PacketDirection.PLAY_TO_CLIENT
            : PacketDirection.PLAY_TO_SERVER;
        if (registration.direction() != PacketDirection.PLAY_BIDIRECTIONAL
            && registration.direction() != receptionDirection) {
            ChocoMochaCore.LOGGER.warn(
                "Dropped packet {} received on unexpected direction {}",
                registration.packetClass().getName(),
                receptionDirection
            );
            return;
        }

        dispatch(registration, envelope.data(), receptionDirection, context);
    }

    private <T extends NetworkPacket> void dispatch(
        RegisteredPacket<T> registration,
        byte[] data,
        PacketDirection receptionDirection,
        IPayloadContext context
    ) {
        ByteBuf raw = Unpooled.wrappedBuffer(data);
        T packet;
        try {
            packet = registration.decoder().apply(new FriendlyByteBuf(raw));
        } finally {
            raw.release();
        }
        PacketContext packetContext = new PacketContext(receptionDirection, context.player(), context::enqueueWork);
        registration.handler().handle(packet, packetContext);
    }

    private record ChannelEnvelope(
        CustomPacketPayload.Type<ChannelEnvelope> type,
        int packetId,
        byte[] data
    ) implements CustomPacketPayload {
    }

    private record RegisteredPacket<T extends NetworkPacket>(
        int id,
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    ) {
    }
}
