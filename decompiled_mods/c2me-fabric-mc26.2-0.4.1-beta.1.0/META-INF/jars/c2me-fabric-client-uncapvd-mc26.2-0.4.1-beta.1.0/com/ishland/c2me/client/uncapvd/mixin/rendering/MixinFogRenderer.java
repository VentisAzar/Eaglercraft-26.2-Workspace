package com.ishland.c2me.client.uncapvd.mixin.rendering;

import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FogRenderer.class)
public class MixinFogRenderer {
   @ModifyArg(
      method = "setupFog",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/fog/FogRenderer;computeFogColor(Lnet/minecraft/client/Camera;FLnet/minecraft/client/multiplayer/ClientLevel;IFLorg/joml/Vector4f;)V"
      ),
      index = 3
   )
   private int overrideViewDistance(int viewDistance) {
      return Math.clamp(viewDistance, 2, 32);
   }
}
