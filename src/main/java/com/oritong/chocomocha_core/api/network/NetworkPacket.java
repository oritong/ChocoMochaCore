package com.oritong.chocomocha_core.api.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Base contract for packets dispatched through {@link NetworkChannel}.
 */
public interface NetworkPacket {
    ResourceLocation typeId();

    void encode(FriendlyByteBuf buffer);
}
