package com.oritong.chocomocha_core.platform.forge;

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
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * Forge {@link SimpleChannel}-backed {@link NetworkChannel}.
 */
public final class ForgeNetworkChannel implements NetworkChannel {
    private final SimpleChannel channel;
    private final AtomicInteger nextMessageId = new AtomicInteger(0);

    public ForgeNetworkChannel(String modId, String name, String protocolVersion) {
        this.channel = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(modId, name),
            () -> protocolVersion,
            protocolVersion::equals,
            protocolVersion::equals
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
        Objects.requireNonNull(decoder, "decoder must not be null");
        Objects.requireNonNull(direction, "direction must not be null");
        Objects.requireNonNull(handler, "handler must not be null");

        Optional<NetworkDirection> forgeDirection = switch (direction) {
            case PLAY_TO_SERVER -> Optional.of(NetworkDirection.PLAY_TO_SERVER);
            case PLAY_TO_CLIENT -> Optional.of(NetworkDirection.PLAY_TO_CLIENT);
            case PLAY_BIDIRECTIONAL -> Optional.empty();
        };

        channel.registerMessage(
            nextMessageId.getAndIncrement(),
            packetClass,
            NetworkPacket::encode,
            decoder,
            (packet, contextSupplier) -> {
                NetworkEvent.Context forgeCtx = contextSupplier.get();
                boolean isClientReception = forgeCtx.getDirection().getReceptionSide() == LogicalSide.CLIENT;
                PacketDirection receptionDirection = isClientReception
                    ? PacketDirection.PLAY_TO_CLIENT
                    : PacketDirection.PLAY_TO_SERVER;
                Player player = isClientReception
                    ? DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> () -> ClientHelper.player().orElse(null))
                    : forgeCtx.getSender();
                PacketContext context = new PacketContext(receptionDirection, player, forgeCtx::enqueueWork);
                handler.handle(packet, context);
                forgeCtx.setPacketHandled(true);
            },
            forgeDirection
        );
    }

    @Override
    public void sendToServer(NetworkPacket packet) {
        Objects.requireNonNull(packet, "packet must not be null");
        channel.sendToServer(packet);
    }

    @Override
    public void sendToPlayer(ServerPlayer player, NetworkPacket packet) {
        Objects.requireNonNull(player, "player must not be null");
        Objects.requireNonNull(packet, "packet must not be null");
        channel.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @Override
    public void sendToTracking(Entity entity, NetworkPacket packet) {
        Objects.requireNonNull(entity, "entity must not be null");
        Objects.requireNonNull(packet, "packet must not be null");
        channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), packet);
    }

    @Override
    public void sendToAll(NetworkPacket packet) {
        Objects.requireNonNull(packet, "packet must not be null");
        channel.send(PacketDistributor.ALL.noArg(), packet);
    }
}
