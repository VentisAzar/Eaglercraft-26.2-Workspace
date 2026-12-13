package net.raphimc.immediatelyfast.injection.mixins.map_atlas_generation;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.MapRenderState;
import net.raphimc.immediatelyfast.feature.map_atlas_generation.MapAtlas;
import net.raphimc.immediatelyfast.injection.interfaces.IMapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GuiGraphicsExtractor.class)
public abstract class MixinGuiGraphicsExtractor {
   @WrapOperation(
      method = "map",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;innerBlit(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lcom/mojang/blaze3d/textures/GpuTextureView;Lcom/mojang/blaze3d/textures/GpuSampler;IIIIFFFFI)V",
         ordinal = 0
      )
   )
   private void modifyTextureCoordinates(
      GuiGraphicsExtractor instance,
      RenderPipeline pipeline,
      GpuTextureView textureView,
      GpuSampler sampler,
      int x0,
      int y0,
      int x1,
      int y1,
      float u0,
      float u1,
      float v0,
      float v1,
      int color,
      Operation<Void> original,
      @Local(name = "mapRenderState", argsOnly = true) MapRenderState mapRenderState
   ) {
      IMapRenderState immediatelyFast$mapRenderState = (IMapRenderState)mapRenderState;
      if (immediatelyFast$mapRenderState.immediatelyFast$getAtlasTextureId() != null
         && immediatelyFast$mapRenderState.immediatelyFast$getAtlasTextureId().equals(mapRenderState.texture)) {
         u0 = (float)immediatelyFast$mapRenderState.immediatelyFast$getAtlasX() / MapAtlas.ATLAS_SIZE;
         u1 = (float)(immediatelyFast$mapRenderState.immediatelyFast$getAtlasX() + 128) / MapAtlas.ATLAS_SIZE;
         v0 = (float)immediatelyFast$mapRenderState.immediatelyFast$getAtlasY() / MapAtlas.ATLAS_SIZE;
         v1 = (float)(immediatelyFast$mapRenderState.immediatelyFast$getAtlasY() + 128) / MapAtlas.ATLAS_SIZE;
      }

      original.call(new Object[]{instance, pipeline, textureView, sampler, x0, y0, x1, y1, u0, u1, v0, v1, color});
   }
}
