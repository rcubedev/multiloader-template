package com.example.examplemod.neoforge.mixin;

import com.example.examplemod.ExampleModConstants;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Bootstrap.class)
public class BootstrapMixin {

    @Inject(method = "bootStrap", at = @At("HEAD"))
    private static void bootStrap(CallbackInfo ci) {
        // Injected into the start of Bootstrap.bootStrap()V
        ExampleModConstants.LOGGER.info("Printed from example mod neoforge mixin, injected into Bootstrap.bootStrap()V");
        //~ if >1.21.1 '.getName()' -> '.name()' {
        ExampleModConstants.LOGGER.info("Minecraft Version: {}", SharedConstants.getCurrentVersion().name());
        //~}
    }
}
