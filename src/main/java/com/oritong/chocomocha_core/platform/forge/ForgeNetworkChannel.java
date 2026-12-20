package com.oritong.chocomocha_core.platform.forge;

import com.oritong.chocomocha_core.ChocoMochaCore;
import com.oritong.chocomocha_core.api.client.ClientHelper;
import com.oritong.chocomocha_core.api.network.NetworkChannel;
import com.oritong.chocomocha_core.api.network.NetworkPacket;
import com.oritong.chocomocha_core.api.network.PacketContext;
import com.oritong.chocomocha_core.api.network.PacketDirection;
import com.oritong.chocomocha_core.api.network.PacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * Forge 1.20.1 {@link SimpleChannel}-backed {@link NetworkChannel}.
 */
public final class ForgeNetworkChannel implements NetworkChannel {
    private final String modId;
    private final ResourceLocation channelId;
    private final String protocolVersion;
    private final SimpleChannel channel;
    private final Map<Class<? extends NetworkPacket>, RegisteredPacket<?>> byClass = new ConcurrentHashMap<>();
    private final Map<ResourceLocation, RegisteredPacket<?>> byTypeId = new ConcurrentHashMap<>();

    public ForgeNetworkChannel(String modId, String name, String protocolVersion) {
        if (modId == null || modId.isBlank()) {
            throw new IllegalArgumentException("modId must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.modId = modId;
        this.channelId = new ResourceLocation(modId, name);
        this.protocolVersion = Objects.requireNonNull(protocolVersion, "protocolVersion must not be null");
        this.channel = NetworkRegistry.newSimpleChannel(
            this.channelId,
            () -> this.protocolVersion,
            this.protocolVersion::equals,
            this.protocolVersion::equals
        );
        this.channel.messageBuilder(ChannelEnvelope.class, 0)
            .encoder(this::encodeEnvelope)
            .decoder(this::decodeEnvelope)
            .consumerMainThread((envelope, ctxSupplier) -> {
                NetworkEvent.Context ctx = ctxSupplier.get();
                handleEnvelope(envelope, ctx);
                ctx.setPacketHandled(true);
            })
            .add();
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
        channel.sendToServer(createEnvelope(packet, PacketDirection.PLAY_TO_SERVER));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, NetworkPacket packet) {
        Objects.requireNonNull(player, "player must not be null");
        channel.send(PacketDistributor.PLAYER.with(() -> player), createEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToTracking(Entity entity, NetworkPacket packet) {
        Objects.requireNonNull(entity, "entity must not be null");
        channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), createEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
    }

    @Override
    public void sendToAll(NetworkPacket packet) {
        channel.send(PacketDistributor.ALL.noArg(), createEnvelope(packet, PacketDirection.PLAY_TO_CLIENT));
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
        return new ChannelEnvelope(registration.typeId(), packet);
    }

    void encodeEnvelope(ChannelEnvelope envelope, FriendlyByteBuf buf) {
        buf.writeResourceLocation(envelope.packetId());
        envelope.packet().encode(buf);
    }

    ChannelEnvelope decodeEnvelope(FriendlyByteBuf buf) {
        ResourceLocation packetId = buf.readResourceLocation();
        RegisteredPacket<?> registration = byTypeId.get(packetId);
        if (registration == null) {
            throw new IllegalArgumentException("Unknown packet id " + packetId + " on channel " + channelId);
        }
        NetworkPacket decoded = Objects.requireNonNull(
            registration.decoder().apply(buf),
            "Packet decoder returned null for " + packetId
        );
        return new ChannelEnvelope(packetId, decoded);
    }

    private void handleEnvelope(ChannelEnvelope envelope, NetworkEvent.Context context) {
        RegisteredPacket<?> registration = byTypeId.get(envelope.packetId());
        if (registration == null) {
            ChocoMochaCore.LOGGER.warn("Received unknown packet id {} on channel {}", envelope.packetId(), channelId);
            return;
        }

        PacketDirection receptionDirection = context.getDirection() == NetworkDirection.PLAY_TO_CLIENT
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
        NetworkEvent.Context context
    ) {
        T typedPacket = registration.packetClass().cast(packet);
        Player player = receptionDirection == PacketDirection.PLAY_TO_SERVER
            ? context.getSender()
            : ClientHelper.player().orElse(null);
        PacketContext packetContext = new PacketContext(receptionDirection, player, context::enqueueWork);
        registration.handler().handle(typedPacket, packetContext);
    }

    private ResourceLocation defaultTypeId(Class<?> packetClass) {
        String sanitized = packetClass.getName()
            .toLowerCase(Locale.ROOT)
            .replace('$', '_')
            .replaceAll("[^a-z0-9/._-]", "_");
        return new ResourceLocation(modId, sanitized);
    }

    record ChannelEnvelope(
        ResourceLocation packetId,
        NetworkPacket packet
    ) {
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
