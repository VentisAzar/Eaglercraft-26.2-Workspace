package com.seibel.distanthorizons.neoforge.mixins.client;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Main.class)
public class MixinMain {
   @Inject(method = "main([Ljava/lang/String;)V", at = @At("HEAD"))
   private static void start(String[] args, CallbackInfo ci) {
   }
}
