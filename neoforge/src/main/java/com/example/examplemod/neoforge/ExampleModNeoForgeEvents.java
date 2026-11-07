package com.example.examplemod.neoforge;

import com.example.examplemod.ExampleModConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@EventBusSubscriber(modid = ExampleModConstants.MOD_ID)
public class ExampleModNeoForgeEvents {

    private ExampleModNeoForgeEvents() {}

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        ExampleModConstants.LOGGER.info("Hello Server! (NeoForge Event)");
    }
}
