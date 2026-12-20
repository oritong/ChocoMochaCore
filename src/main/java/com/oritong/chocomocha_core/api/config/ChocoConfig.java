package com.oritong.chocomocha_core.api.config;

import java.nio.file.Path;

/**
 * Common configuration lifecycle contract.
 */
public interface ChocoConfig {
    Path path();

    void load();

    void save();
}
