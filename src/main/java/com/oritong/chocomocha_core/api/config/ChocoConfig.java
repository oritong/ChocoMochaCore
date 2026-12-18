package com.oritong.chocomocha_core.api.config;

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Common configuration lifecycle contract.
 */
public interface ChocoConfig {
    Path path();

    void load();

    void save();

    static <T> T update(T value, Consumer<T> editor) {
        editor.accept(value);
        return value;
    }
}
