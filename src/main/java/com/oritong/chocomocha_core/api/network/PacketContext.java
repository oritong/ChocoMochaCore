package com.oritong.chocomocha_core.api.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;
import java.util.concurrent.Executor;

/**
 * Execution context passed to {@link PacketHandler} when a packet arrives.
 */
public final class PacketContext {
    private final PacketDirection direction;
    private final Player player;
    private final Executor workQueue;

    public PacketContext(PacketDirection direction, Player player, Executor workQueue) {
        this.direction = Objects.requireNonNull(direction, "direction must not be null");
        this.player = player;
        this.workQueue = Objects.requireNonNull(workQueue, "workQueue must not be null");
    }

    public PacketDirection direction() {
        return direction;
    }

    public ServerPlayer sender() {
        return player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
    }

    public Player player() {
        return player;
    }

    public boolean isClient() {
        return direction == PacketDirection.PLAY_TO_CLIENT;
    }

    public void enqueueWork(Runnable task) {
        workQueue.execute(Objects.requireNonNull(task, "task must not be null"));
    }
}
