package com.oritong.chocomocha_core.api.platform;

import java.nio.file.Path;

/**
 * Abstraction over mod loader and runtime environment services.
 */
public interface PlatformServices {
    String loaderName();

    boolean isClient();

    boolean isModLoaded(String modId);

    Path configDir();

    Path gameDir();
}
