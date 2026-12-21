package com.oritong.chocomocha_core.api.platform;

import com.oritong.chocomocha_core.api.client.ChocoConfigScreens;
import com.oritong.chocomocha_core.api.config.JsonConfig;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;

class ChocoConfigScreensServerSafetyTest {
    static final class DummyConfig {
        public boolean enabled = true;
    }

    @AfterEach
    void tearDown() {
        ChocoPlatform.resetForTests();
    }

    @Test
    void registerJsonConfigIsNoOpOnDedicatedServer(@TempDir Path tempDir) {
        ChocoPlatform.resetForTests();
        ChocoPlatform.bind(new PlatformServices() {
            @Override
            public String loaderName() {
                return "ServerStub";
            }

            @Override
            public boolean isClient() {
                return false;
            }

            @Override
            public boolean isModLoaded(String modId) {
                return false;
            }

            @Override
            public Path configDir() {
                return tempDir;
            }

            @Override
            public Path gameDir() {
                return tempDir;
            }
        });

        AtomicBoolean called = new AtomicBoolean(false);
        ChocoConfigScreens.bindRegistrar((modId, factory) -> called.set(true));

        JsonConfig<DummyConfig> config = new JsonConfig<>(tempDir.resolve("dummy.json"), DummyConfig.class, DummyConfig::new);
        ChocoConfigScreens.registerJsonConfig("dummy", config, Component.literal("Dummy"));
        ChocoConfigScreens.register("dummy", parent -> parent);

        assertFalse(called.get(), "ConfigScreenRegistrar must not be invoked on dedicated server");
    }
}
