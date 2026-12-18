package com.oritong.chocomocha_core;

import com.oritong.chocomocha_core.api.platform.ChocoPlatform;
import com.oritong.chocomocha_core.api.platform.PlatformServices;
import com.oritong.chocomocha_core.platform.forge.ForgeCoreBootstrap;
import com.oritong.chocomocha_core.platform.forge.ForgePlatformServices;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(ChocoMochaCore.MOD_ID)
public final class ChocoMochaCore {
    public static final String MOD_ID = "chocomocha_core";
    public static final String MOD_NAME = "Choco Mocha Core";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    public ChocoMochaCore() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        if (!ChocoPlatform.isBound()) {
            ChocoPlatform.bind(new ForgePlatformServices());
        }
        ForgeCoreBootstrap.initCore(modBus);
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("{} initialized on {}", MOD_NAME, platform().loaderName());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public static PlatformServices platform() {
        return ChocoPlatform.services();
    }
}
