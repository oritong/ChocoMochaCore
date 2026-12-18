package com.oritong.chocomocha_core.api.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;
import java.util.Optional;

/**
 * Client-side utility helpers. Should only be invoked on the physical client.
 */
public final class ClientHelper {
    private ClientHelper() {
    }

    public static Optional<Player> player() {
        return Optional.ofNullable(Minecraft.getInstance().player);
    }

    public static boolean isClientThread() {
        return Minecraft.getInstance().isSameThread();
    }

    public static void execute(Runnable task) {
        Minecraft.getInstance().execute(Objects.requireNonNull(task, "task must not be null"));
    }

    public static boolean isShiftDown() {
        return Screen.hasShiftDown();
    }

    public static boolean isControlDown() {
        return Screen.hasControlDown();
    }

    public static boolean isAltDown() {
        return Screen.hasAltDown();
    }
}
