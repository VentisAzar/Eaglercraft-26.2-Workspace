package net.fabricmc.fabric.api.client.rendering.v1;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Optional;

public interface FabricRenderPipeline {
   default boolean usePipelineDrawModeForGui() {
      throw new AssertionError("Implemented in Mixin");
   }

   interface Builder {
      default com.mojang.blaze3d.pipeline.RenderPipeline.Builder withUsePipelineDrawModeForGui(boolean usePipelineDrawMode) {
         throw new AssertionError("Implemented in Mixin");
      }

      default com.mojang.blaze3d.pipeline.RenderPipeline.Builder withoutUsePipelineDrawModeForGui() {
         throw new AssertionError("Implemented in Mixin");
      }
   }

   interface Snippet {
      default Optional<Boolean> usePipelineDrawModeForGui() {
         throw new AssertionError("Implemented in Mixin");
      }

      static com.mojang.blaze3d.pipeline.RenderPipeline.Snippet withPipelineDrawModeForGui(
         com.mojang.blaze3d.pipeline.RenderPipeline.Snippet base, boolean usePipelineDrawMode
      ) {
         return RenderPipeline.builder(new com.mojang.blaze3d.pipeline.RenderPipeline.Snippet[]{base})
            .withUsePipelineDrawModeForGui(usePipelineDrawMode)
            .buildSnippet();
      }

      static com.mojang.blaze3d.pipeline.RenderPipeline.Snippet withoutPipelineDrawModeForGui(com.mojang.blaze3d.pipeline.RenderPipeline.Snippet base) {
         return RenderPipeline.builder(new com.mojang.blaze3d.pipeline.RenderPipeline.Snippet[]{base}).withoutUsePipelineDrawModeForGui().buildSnippet();
      }
   }
}
