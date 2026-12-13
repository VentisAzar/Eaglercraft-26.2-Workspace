package net.raphimc.immediatelyfast.injection.mixins.enhanced_batching.compat.iris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup.TextureBinding;
import net.raphimc.immediatelyfast.injection.interfaces.IIris_OuterWrappedRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.renderer.feature.RenderTypeFeatureRenderer$Group")
public abstract class MixinRenderTypeFeatureRenderer_Group {
   @ModifyExpressionValue(
      method = "getOrAddDraw",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/feature/RenderTypeFeatureRenderer$Group;canReorder:Z", opcode = 180)
   )
   private boolean fixOrder(boolean original, @Local(name = "renderType", argsOnly = true) RenderType renderType) {
      if (immediatelyFast$isBannerPattern(renderType)) {
         return false;
      } else {
         return renderType instanceof IIris_OuterWrappedRenderType wrappedRenderType
               && immediatelyFast$isBannerPattern(wrappedRenderType.immediatelyFast$getWrapped())
            ? false
            : original;
      }
   }

   @Unique
   private static boolean immediatelyFast$isBannerPattern(RenderType renderType) {
      return renderType.state.textures.get("Sampler0") instanceof TextureBinding textureBinding && textureBinding.location().equals(Sheets.BANNER_SHEET);
   }
}
