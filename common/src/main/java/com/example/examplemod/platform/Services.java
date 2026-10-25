package com.example.examplemod.platform;

import java.util.ServiceLoader;

public final class Services {

    private Services() {}

    public static final PlatformHelper PLATFORM = load(PlatformHelper.class);

    public static <T> T load(Class<T> clazz) {
        T service = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Failed to locate service for " + clazz.getName()));
        return service;
    }
}
