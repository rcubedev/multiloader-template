package com.example.examplemod.platform;

import java.nio.file.Path;

public interface PlatformHelper {

    static PlatformHelper getInstance() {
        return Services.PLATFORM;
    }

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path getConfigDir();
}
