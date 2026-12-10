package com.example.examplemod.mixin;

import com.example.examplemod.ExampleModConstants;
import net.minecraft.SharedConstants;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {

    @Inject(method = "loadLevel", at = @At("HEAD"))
    private void loadLevel(CallbackInfo ci) {
        // Injected into the start of MinecraftServer.loadLevel()V
        ExampleModConstants.LOGGER.info("Printed from example mod common mixin, injected into MinecraftServer.loadLevel()V");
        //~ if >1.21.1 '.getName()' -> '.name()' {
        ExampleModConstants.LOGGER.info("Minecraft Version: {}", SharedConstants.getCurrentVersion().name());
        //~}
    }
}
