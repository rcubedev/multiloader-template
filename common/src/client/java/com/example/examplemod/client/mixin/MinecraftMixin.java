package com.example.examplemod.client.mixin;

import com.example.examplemod.ExampleModConstants;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {

    @Inject(method = "run", at = @At("HEAD"))
    private void run(CallbackInfo ci) {
        // Injected into the start of Minecraft.run()V
        ExampleModConstants.LOGGER.info("Printed from example mod client mixin, injected into Minecraft.run()V");
    }
}
