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
        Minecraft mc = Minecraft.getInstance();
        return mc == null ? Optional.empty() : Optional.ofNullable(mc.player);
    }

    public static boolean isClientThread() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.isSameThread();
    }

    public static void execute(Runnable task) {
        Objects.requireNonNull(task, "task must not be null");
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            throw new IllegalStateException("Minecraft client instance is not available");
        }
        mc.execute(task);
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
