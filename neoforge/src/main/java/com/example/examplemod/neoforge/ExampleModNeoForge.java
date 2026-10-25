package com.example.examplemod.neoforge;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.ExampleModConstants;
import net.neoforged.fml.common.Mod;

@Mod(value = ExampleModConstants.MOD_ID)
public class ExampleModNeoForge {

    public ExampleModNeoForge() {
        ExampleModConstants.LOGGER.info("Hello World! (NeoForge)");
        ExampleMod.initialize();
    }
}
