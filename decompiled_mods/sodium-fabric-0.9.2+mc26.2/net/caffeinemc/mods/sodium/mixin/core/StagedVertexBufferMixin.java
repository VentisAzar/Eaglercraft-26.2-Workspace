package net.caffeinemc.mods.sodium.mixin.core;

import com.mojang.blaze3d.systems.GpuDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.renderer.StagedVertexBuffer$GpuBufferPool")
public abstract class StagedVertexBufferMixin {
   @Shadow
   protected abstract void tryRecycleBuffers();

   @Redirect(method = "acquire", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/StagedVertexBuffer$GpuBufferPool;tryRecycleBuffers()V"))
   private void sodium$ignore(@Coerce Object instance) {
   }

   @Inject(method = "endFrame", at = @At("RETURN"))
   private void sodium$onEndFrame(GpuDevice device, CallbackInfo ci) {
      this.tryRecycleBuffers();
   }
}
