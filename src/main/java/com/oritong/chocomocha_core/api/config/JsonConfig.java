package com.oritong.chocomocha_core.api.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Lightweight JSON-backed configuration holder implementing {@link ChocoConfig}.
 */
public final class JsonConfig<T> implements ChocoConfig {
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

    public synchronized T get() {
        if (value == null) {
            load();
        }
        return value;
    }

    public synchronized T update(Consumer<T> editor) {
        Objects.requireNonNull(editor, "editor must not be null");
        T current = ChocoConfig.update(get(), editor);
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
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, gson.toJson(value), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException("Failed to write config file: " + path, ex);
        }
    }
}
