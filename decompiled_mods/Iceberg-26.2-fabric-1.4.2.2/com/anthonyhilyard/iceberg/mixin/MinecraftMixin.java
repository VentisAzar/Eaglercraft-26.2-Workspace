package com.anthonyhilyard.iceberg.mixin;

import com.anthonyhilyard.iceberg.events.client.RenderTickEvents;
import com.anthonyhilyard.iceberg.renderer.CustomItemRenderer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
   @Inject(
      method = "renderFrame",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=extract")
   )
   public void runTick(CallbackInfo ci) {
      Minecraft instance = (Minecraft)this;
      RenderTickEvents.START.invoker().onStart(instance.getDeltaTracker());
      CustomItemRenderer.onRenderTickStart();
   }
}
