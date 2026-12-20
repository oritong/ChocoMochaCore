package com.oritong.chocomocha_core.api.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void backsUpMalformedJsonAndRegeneratesDefaults(@TempDir Path tempDir) throws IOException {
        Path configFile = tempDir.resolve("broken.json");
        Files.writeString(configFile, "{ invalid json,, }", StandardCharsets.UTF_8);

        JsonConfig<SampleSettings> config = new JsonConfig<>(configFile, SampleSettings.class, SampleSettings::new);
        SampleSettings recovered = config.get();

        assertEquals(16, recovered.maxQueueSize);
        assertTrue(recovered.enableDetails);

        List<Path> backups;
        try (Stream<Path> files = Files.list(tempDir)) {
            backups = files
                .filter(p -> p.getFileName().toString().startsWith("broken.json.corrupt-"))
                .toList();
        }
        assertEquals(1, backups.size(), "Expected one backup file for malformed JSON");
    }

    @Test
    void rollsBackInMemoryStateWhenUpdateThrows(@TempDir Path tempDir) {
        Path configFile = tempDir.resolve("rollback.json");
        JsonConfig<SampleSettings> config = new JsonConfig<>(configFile, SampleSettings.class, SampleSettings::new);
        assertEquals(16, config.get().maxQueueSize);

        assertThrows(IllegalStateException.class, () -> config.update(settings -> {
            settings.maxQueueSize = 999;
            throw new IllegalStateException("boom");
        }));

        assertEquals(16, config.get().maxQueueSize);
    }
}
