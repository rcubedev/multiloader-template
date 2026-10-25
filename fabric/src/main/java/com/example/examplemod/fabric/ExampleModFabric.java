package com.example.examplemod.fabric;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.ExampleModConstants;
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.ModInitializer;

@Entrypoint
public final class ExampleModFabric implements ModInitializer {

    public ExampleModFabric() {}

    @Override
    public void onInitialize() {
        ExampleModConstants.LOGGER.info("Hello World! (Fabric)");
        ExampleMod.initialize();
    }
}
