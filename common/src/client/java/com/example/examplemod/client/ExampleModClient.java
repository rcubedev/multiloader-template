package com.example.examplemod.client;

import com.example.examplemod.ExampleModConstants;

public final class ExampleModClient {

    private ExampleModClient() {}

    public static void initialize() {
        ExampleModConstants.LOGGER.info("Hello Client! (common init)");
    }
}
