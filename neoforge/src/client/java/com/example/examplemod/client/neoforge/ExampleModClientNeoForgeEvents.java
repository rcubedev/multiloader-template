package com.example.examplemod.client.neoforge;

import com.example.examplemod.ExampleModConstants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

@EventBusSubscriber(modid = ExampleModConstants.MOD_ID, value = Dist.CLIENT)
public class ExampleModClientNeoForgeEvents {

    private ExampleModClientNeoForgeEvents() {}

    @SubscribeEvent
    public static void onClientSetup(ClientPlayerNetworkEvent.LoggingIn event) {
        ExampleModConstants.LOGGER.info("Hello Client! (NeoForge LoggingIn Event)");
    }

    /*@SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        ExampleModConstants.LOGGER.info("Hello Client! (NeoForge Setup Event)");
    }*/
}
