package com.example.examplemod;

import com.example.examplemod.platform.PlatformHelper;

public final class ExampleMod {

    private ExampleMod() {}

    public static void initialize() {
        ExampleModConstants.LOGGER.info("Hello World! (common init)");
        if (PlatformHelper.getInstance().isModLoaded("examplemod")) {
            ExampleModConstants.LOGGER.info("ExampleMod is loaded!");
        }
    }
}
