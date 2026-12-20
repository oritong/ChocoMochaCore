package com.oritong.chocomocha_core.api.platform;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChocoPlatformTest {
    @AfterEach
    void tearDown() {
        ChocoPlatform.resetForTests();
    }

    @Test
    void discoversSpiPlatformAutomatically() {
        ChocoPlatform.resetForTests();
        assertFalse(ChocoPlatform.isBound());

        PlatformServices resolved = ChocoPlatform.services();
        assertTrue(ChocoPlatform.isBound());
        assertEquals("NeoForge", resolved.loaderName());
    }

    @Test
    void bindsAndRejectsDuplicateBinding() {
        ChocoPlatform.resetForTests();
        assertFalse(ChocoPlatform.isBound());

        PlatformServices stub = new PlatformServices() {
            @Override
            public String loaderName() {
                return "NeoForge";
            }

            @Override
            public boolean isClient() {
                return true;
            }

            @Override
            public boolean isModLoaded(String modId) {
                return "chocomocha_core".equals(modId);
            }

            @Override
            public Path configDir() {
                return Path.of("config");
            }

            @Override
            public Path gameDir() {
                return Path.of(".");
            }
        };

        ChocoPlatform.bind(stub);
        assertTrue(ChocoPlatform.isBound());
        assertEquals("NeoForge", ChocoPlatform.services().loaderName());
        assertTrue(ChocoPlatform.services().isModLoaded("chocomocha_core"));
        assertThrows(IllegalStateException.class, () -> ChocoPlatform.bind(stub));
    }
}
