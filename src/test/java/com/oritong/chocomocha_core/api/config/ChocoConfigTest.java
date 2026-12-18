package com.oritong.chocomocha_core.api.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChocoConfigTest {
    static final class SampleSettings {
        int maxQueueSize = 16;
        boolean enableDetails = true;
    }

    @Test
    void createsDefaultsUpdatesAndReloads(@TempDir Path tempDir) {
        Path configFile = tempDir.resolve("nested/chocomocha.json");
        JsonConfig<SampleSettings> config = new JsonConfig<>(configFile, SampleSettings.class, SampleSettings::new);

        SampleSettings initial = config.get();
        assertEquals(16, initial.maxQueueSize);
        assertTrue(initial.enableDetails);
        assertTrue(Files.exists(configFile));

        config.update(settings -> {
            settings.maxQueueSize = 64;
            settings.enableDetails = false;
        });

        JsonConfig<SampleSettings> reloaded = new JsonConfig<>(configFile, SampleSettings.class, SampleSettings::new);
        reloaded.load();
        assertEquals(64, reloaded.get().maxQueueSize);
        assertFalse(reloaded.get().enableDetails);
    }

    private static void assertFalse(boolean condition) {
        org.junit.jupiter.api.Assertions.assertFalse(condition);
    }
}
