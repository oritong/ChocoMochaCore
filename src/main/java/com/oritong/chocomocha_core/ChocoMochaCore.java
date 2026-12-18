package com.oritong.chocomocha_core;

import com.oritong.chocomocha_core.api.platform.ChocoPlatform;
import com.oritong.chocomocha_core.api.platform.PlatformServices;
import com.oritong.chocomocha_core.platform.neoforge.NeoForgeCoreBootstrap;
import com.oritong.chocomocha_core.platform.neoforge.NeoForgePlatformServices;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ChocoMochaCore.MOD_ID)
public final class ChocoMochaCore {
    public static final String MOD_ID = "chocomocha_core";
    public static final String MOD_NAME = "Choco Mocha Core";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    public ChocoMochaCore(IEventBus modBus, ModContainer container) {
        if (!ChocoPlatform.isBound()) {
            ChocoPlatform.bind(new NeoForgePlatformServices(container));
        }
        NeoForgeCoreBootstrap.initCore(modBus, container);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("{} initialized on {}", MOD_NAME, platform().loaderName());
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static PlatformServices platform() {
        return ChocoPlatform.services();
    }
}
