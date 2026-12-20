package com.oritong.chocomocha_core.platform.neoforge;

import com.oritong.chocomocha_core.ChocoMochaCore;
import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.chocomocha_core.api.network.PacketContext;
import com.oritong.chocomocha_core.api.network.PacketDirection;
import com.oritong.chocomocha_core.api.network.PacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * NeoForge 1.21.1 {@link CustomPacketPayload}-backed {@link NetworkChannel}.
 */
public final class NeoForgeNetworkChannel implements NetworkChannel {
    private final String modId;
    private final CustomPacketPayload.Type<ChannelEnvelope> payloadType;
    private final String protocolVersion;
    private final Map<Class<? extends NetworkPacket>, RegisteredPacket<?>> byClass = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, RegisteredPacket<?>> byTypeId = new ConcurrentHashMap<>();

    public NeoForgeNetworkChannel(String modId, String name, String protocolVersion) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.modId = modId;
        this.payloadType = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(modId, name));
        this.protocolVersion = Objects.requireNonNull(protocolVersion, "protocolVersion must not be null");

        NeoForgeCoreBootstrap.onModBus(modId, modBus -> modBus.addListener(this::onRegisterPayloadHandlers));
    }

    private void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(protocolVersion);
        registrar.playBidirectional(payloadType, createCodec(), this::handleEnvelope);
    }

    StreamCodec<FriendlyByteBuf, ChannelEnvelope> createCodec() {
        return StreamCodec.of(
            (buf, envelope) -> {
                buf.writeResourceLocation(envelope.packetId());
                envelope.packet().encode(buf);
            },
            buf -> {
                ResourceLocation packetId = buf.readResourceLocation();
                RegisteredPacket<?> registration = byTypeId.get(packetId);
                if (registration == null) {
                    throw new IllegalArgumentException(
                        "Unknown packet id " + packetId + " on channel " + payloadType.id()
                    );
                }
                NetworkPacket decoded = Objects.requireNonNull(
                    registration.decoder().apply(buf),
                    "Packet decoder returned null for " + packetId
                );
                return new ChannelEnvelope(payloadType, packetId, decoded);
            }
        );
    }

    @Override
    public <T extends NetworkPacket> void register(
        ResourceLocation typeId,
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    ) {
        registerInternal(
            Objects.requireNonNull(typeId, "typeId must not be null"),
            true,
            packetClass,
            decoder,
            direction,
            handler
        );
    }

    @Override
    public <T extends NetworkPacket> void register(
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    ) {
        Objects.requireNonNull(packetClass, "packetClass must not be null");
        registerInternal(defaultTypeId(packetClass), false, packetClass, decoder, direction, handler);
    }

    private <T extends NetworkPacket> void registerInternal(
        ResourceLocation typeId,
        boolean explicitTypeId,
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    ) {
        Objects.requireNonNull(packetClass, "packetClass must not be null");
        Objects.requireNonNull(decoder, "decoder must not be null");
        Objects.requireNonNull(direction, "direction must not be null");
        Objects.requireNonNull(handler, "handler must not be null");

        RegisteredPacket<T> registration = new RegisteredPacket<>(
            typeId,
            explicitTypeId,
            packetClass,
            decoder,
            direction,
            handler
        );
        if (byClass.putIfAbsent(packetClass, registration) != null) {
            throw new IllegalArgumentException("Packet class already registered on channel: " + packetClass.getName());
        }
        if (byTypeId.putIfAbsent(typeId, registration) != null) {
            byClass.remove(packetClass, registration);
            throw new IllegalArgumentException("Packet typeId already registered on channel: " + typeId);
        }
    }

    @Override
    public void sendToServer(NetworkPacket packet) {
        PacketDistributor.sendToServer(createEnvelope(packet, PacketDirection.PLAY_TO_SERVER));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, NetworkPacket packet) {
        Objects.requireNonNull(player, "player must not be null");
        PacketDistributor.sendToPlayer(player, createEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToTracking(Entity entity, NetworkPacket packet) {
        Objects.requireNonNull(entity, "entity must not be null");
        PacketDistributor.sendToPlayersTrackingEntity(entity, createEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToAll(NetworkPacket packet) {
        PacketDistributor.sendToAllPlayers(createEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    ChannelEnvelope createEnvelope(NetworkPacket packet, PacketDirection targetDirection) {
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
        if (registration.explicitTypeId() && !registration.typeId().equals(packet.typeId())) {
            throw new IllegalStateException(
                "Packet " + packet.getClass().getName() + " returned typeId " + packet.typeId()
                    + " but was registered with " + registration.typeId()
            );
        }
        return new ChannelEnvelope(payloadType, registration.typeId(), packet);
    }

    private void handleEnvelope(ChannelEnvelope envelope, IPayloadContext context) {
        RegisteredPacket<?> registration = byTypeId.get(envelope.packetId());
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

        dispatch(registration, envelope.packet(), receptionDirection, context);
    }

    private <T extends NetworkPacket> void dispatch(
        RegisteredPacket<T> registration,
        NetworkPacket packet,
        PacketDirection receptionDirection,
        IPayloadContext context
    ) {
        T typedPacket = registration.packetClass().cast(packet);
        PacketContext packetContext = new PacketContext(receptionDirection, context.player(), context::enqueueWork);
        registration.handler().handle(typedPacket, packetContext);
    }

    private ResourceLocation defaultTypeId(Class<?> packetClass) {
        String sanitized = packetClass.getName()
            .toLowerCase(Locale.ROOT)
            .replace('$', '_')
            .replaceAll("[^a-z0-9/._-]", "_");
        return ResourceLocation.fromNamespaceAndPath(modId, sanitized);
    }

    record ChannelEnvelope(
        CustomPacketPayload.Type<ChannelEnvelope> type,
        ResourceLocation packetId,
        NetworkPacket packet
    ) implements CustomPacketPayload {
    }

    private record RegisteredPacket<T extends NetworkPacket>(
        ResourceLocation typeId,
        boolean explicitTypeId,
        Class<T> packetClass,
        Function<FriendlyByteBuf, T> decoder,
        PacketDirection direction,
        PacketHandler<T> handler
    ) {
    }
}
