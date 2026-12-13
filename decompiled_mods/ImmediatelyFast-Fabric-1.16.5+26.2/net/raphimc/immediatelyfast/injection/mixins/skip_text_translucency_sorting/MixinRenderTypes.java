package net.raphimc.immediatelyfast.injection.mixins.skip_text_translucency_sorting;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderSetup.RenderSetupBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = RenderTypes.class, priority = 500)
public abstract class MixinRenderTypes {
   @Redirect(
      method = {"lambda$static$22", "lambda$static$23", "lambda$static$25"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/rendertype/RenderSetup$RenderSetupBuilder;sortOnUpload()Lnet/minecraft/client/renderer/rendertype/RenderSetup$RenderSetupBuilder;"
      )
   )
   private static RenderSetupBuilder disableTranslucencySorting(RenderSetupBuilder instance) {
      return instance;
   }
}
