package net.fabricmc.fabric.mixin.client.rendering;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import java.util.Optional;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderPipeline;
import net.fabricmc.fabric.impl.client.rendering.FabricRenderPipelineInternals;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Snippet.class)
class RenderPipelineSnippetMixin implements FabricRenderPipeline.Snippet {
   @Unique
   private final Optional<Boolean> usePipelineDrawModeForGui = FabricRenderPipelineInternals.getScopedUsePipelineVertexFormatForGui();

   private RenderPipelineSnippetMixin() {
   }

   @Override
   public Optional<Boolean> usePipelineDrawModeForGui() {
      return this.usePipelineDrawModeForGui;
   }

   @ModifyReturnValue(method = "toString", at = @At("RETURN"))
   private String modifyToStringToIncludeFabricExtraData(String original) {
      return original.substring(0, original.length() - 1)
         + ", usePipelineDrawModeForGui="
         + this.usePipelineDrawModeForGui()
         + original.substring(original.length() - 1);
   }

   @ModifyReturnValue(method = "equals", at = @At("RETURN"))
   private boolean modifyEqualsToIncludeFabricExtraData(boolean original, Object other) {
      return original
         && other instanceof FabricRenderPipeline.Snippet otherSnippet
         && this.usePipelineDrawModeForGui().equals(otherSnippet.usePipelineDrawModeForGui());
   }

   @ModifyReturnValue(method = "hashCode", at = @At("RETURN"))
   private int modifyHashCodeToIncludeFabricExtraData(int original) {
      return hashCombiner(original, this.usePipelineDrawModeForGui().hashCode());
   }

   @Unique
   private static int hashCombiner(int x, int y) {
      return x * 31 + y;
   }
}
