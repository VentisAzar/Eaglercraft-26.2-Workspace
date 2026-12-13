package net.raphimc.immediatelyfast.injection.mixins.fast_text_lookup;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.feature.TextFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "net.minecraft.client.renderer.feature.TextFeatureRenderer$GlyphRenderer")
public abstract class MixinTextFeatureRenderer_GlyphRenderer {
   @Unique
   private RenderType immediatelyFast$lastRenderType;
   @Unique
   private VertexConsumer immediatelyFast$lastVertexConsumer;

   @Redirect(
      method = "acceptRenderable",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/feature/TextFeatureRenderer;getVertexBuilder(Lnet/minecraft/client/renderer/rendertype/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
      )
   )
   private VertexConsumer reduceGetVertexBuilderCalls(TextFeatureRenderer instance, RenderType renderType) {
      if (this.immediatelyFast$lastRenderType != renderType) {
         this.immediatelyFast$lastRenderType = renderType;
         this.immediatelyFast$lastVertexConsumer = instance.getVertexBuilder(renderType);
      }

      return this.immediatelyFast$lastVertexConsumer;
   }
}
