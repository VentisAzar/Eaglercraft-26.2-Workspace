package net.raphimc.immediatelyfast.injection.mixins.enhanced_batching;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer$Group")
public abstract class MixinRenderTypeFeatureRenderer_Group {
   @ModifyVariable(method = "<init>", at = @At("HEAD"), name = "canReorder", argsOnly = true)
   private static boolean forceReorderability(boolean canReorder) {
      return true;
   }
}
