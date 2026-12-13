package com.noxcrew.noxesium.core.fabric.mixin.fix;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.CompareOp;
import java.util.Optional;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(RenderPipelines.class)
public abstract class FixTextDisplayTransparencyMixin {
   @WrapOperation(
      method = "<clinit>",
      at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/pipeline/RenderPipeline$Builder;build()Lcom/mojang/blaze3d/pipeline/RenderPipeline;")
   )
   private static RenderPipeline onBuildPipeline(Builder instance, Operation<RenderPipeline> original) {
      Optional<Identifier> location = ((RenderPipelineBuilderExt)instance).getLocation();
      if (location.isPresent()) {
         String path = location.get().getPath();
         if (path.equals("pipeline/text_background")) {
            instance.withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false));
         }
      }

      return (RenderPipeline)original.call(new Object[]{instance});
   }
}
