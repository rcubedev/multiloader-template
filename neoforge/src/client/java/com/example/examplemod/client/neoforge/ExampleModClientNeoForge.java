package com.example.examplemod.client.neoforge;

import com.example.examplemod.ExampleModConstants;
import com.example.examplemod.client.ExampleModClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = ExampleModConstants.MOD_ID, dist = Dist.CLIENT)
public class ExampleModClientNeoForge {

    public ExampleModClientNeoForge() {
        ExampleModConstants.LOGGER.info("Hello Client! (NeoForge)");
        ExampleModClient.initialize();
    }
}