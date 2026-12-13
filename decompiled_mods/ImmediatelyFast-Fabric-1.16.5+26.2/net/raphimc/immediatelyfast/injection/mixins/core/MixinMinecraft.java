package net.raphimc.immediatelyfast.injection.mixins.core;

import net.minecraft.client.Minecraft;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
   @Inject(
      method = "<init>",
      at = @At(
         value = "INVOKE",
         target = "Lcom/mojang/blaze3d/systems/RenderSystem;initRenderer(Lcom/mojang/blaze3d/systems/GpuDevice;)V",
         shift = Shift.AFTER
      )
   )
   private static void hookRendererInit(CallbackInfo ci) {
      ImmediatelyFast.onRenderSystemInit();
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void hookConstructor(CallbackInfo ci) {
      ImmediatelyFast.lateInit();
   }

   @Inject(method = "setLevel", at = @At("HEAD"))
   private void hookLevelChange(CallbackInfo ci) {
      ImmediatelyFast.onLevelChange();
   }
}
