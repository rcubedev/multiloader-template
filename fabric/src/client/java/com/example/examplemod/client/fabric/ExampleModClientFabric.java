package com.example.examplemod.client.fabric;

import com.example.examplemod.ExampleModConstants;
import com.example.examplemod.client.ExampleModClient;
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.ClientModInitializer;

@Entrypoint
public final class ExampleModClientFabric implements ClientModInitializer {

    public ExampleModClientFabric() {}

    @Override
    public void onInitializeClient() {
        ExampleModConstants.LOGGER.info("Hello Client! (Fabric)");
        ExampleModClient.initialize();
    }
}
