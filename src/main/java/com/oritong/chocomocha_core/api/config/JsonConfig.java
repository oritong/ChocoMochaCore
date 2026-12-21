package com.oritong.chocomocha_core.api.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Lightweight JSON-backed configuration holder implementing {@link ChocoConfig}.
 */
public final class JsonConfig<T> implements ChocoConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger(JsonConfig.class);
    private static final Gson DEFAULT_GSON = new GsonBuilder()
        .setPrettyPrinting()
        .disableHtmlEscaping()
        .create();

    private final Path path;
    private final Class<T> type;
    private final Supplier<T> defaultFactory;
    private final Gson gson;
    private T value;

    public JsonConfig(Path path, Class<T> type, Supplier<T> defaultFactory) {
        this(path, type, defaultFactory, DEFAULT_GSON);
    }

    public JsonConfig(Path path, Class<T> type, Supplier<T> defaultFactory, Gson gson) {
        this.path = Objects.requireNonNull(path, "path must not be null");
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.defaultFactory = Objects.requireNonNull(defaultFactory, "defaultFactory must not be null");
        this.gson = Objects.requireNonNull(gson, "gson must not be null");
    }

    @Override
    public Path path() {
        return path;
    }

    public Supplier<T> defaultFactory() {
        return defaultFactory;
    }

    public T createDefault() {
        return Objects.requireNonNull(defaultFactory.get(), "defaultFactory returned null");
    }

    public synchronized T get() {
        if (value == null) {
            load();
        }
        return value;
    }

    public synchronized T update(Consumer<T> editor) {
        Objects.requireNonNull(editor, "editor must not be null");
        T current = get();
        try {
            editor.accept(current);
        } catch (RuntimeException ex) {
            if (Files.exists(path)) {
                load();
            } else {
                value = null;
            }
            throw ex;
        }
        save();
        return current;
    }

    @Override
    public synchronized void load() {
        if (Files.exists(path)) {
            try {
                String raw = Files.readString(path, StandardCharsets.UTF_8);
                T parsed = gson.fromJson(raw, type);
                if (parsed != null) {
                    value = parsed;
                    return;
                }
                LOGGER.warn("Config file {} was empty or null; backing up and regenerating defaults.", path);
                backupCorruptFile();
            } catch (JsonParseException ex) {
                LOGGER.warn("Malformed JSON in config file {}; backing up and regenerating defaults.", path, ex);
                backupCorruptFile();
            } catch (IOException ex) {
                throw new UncheckedIOException("Failed to read config file: " + path, ex);
            }
        }
        value = Objects.requireNonNull(defaultFactory.get(), "defaultFactory returned null");
        save();
    }

    @Override
    public synchronized void save() {
        if (value == null) {
            value = Objects.requireNonNull(defaultFactory.get(), "defaultFactory returned null");
        }
        Path tmp = null;
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            tmp = Files.createTempFile(
                parent != null ? parent : Path.of("."),
                path.getFileName().toString() + ".",
                ".tmp"
            );
            Files.writeString(tmp, gson.toJson(value), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            if (tmp != null) {
                try {
                    Files.deleteIfExists(tmp);
                } catch (IOException suppressed) {
                    ex.addSuppressed(suppressed);
                }
            }
            throw new UncheckedIOException("Failed to write config file: " + path, ex);
        }
    }

    private void backupCorruptFile() {
        Path backup = path.resolveSibling(path.getFileName() + ".corrupt-" + Instant.now().toEpochMilli() + ".bak");
        try {
            Files.move(path, backup, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            LOGGER.warn("Failed to back up corrupt config file {} to {}", path, backup, ex);
        }
    }
}
