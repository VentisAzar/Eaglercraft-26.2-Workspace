package net.fabricmc.fabric.impl.client.rendering;

import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import java.util.Optional;
import java.util.function.Supplier;

public final class FabricRenderPipelineInternals {
   private static final ThreadLocal<Optional<Boolean>> SCOPED_SNIPPET_USE_PIPELINE_VERTEX_FORMAT_FOR_GUI = ThreadLocal.withInitial(Optional::empty);

   private FabricRenderPipelineInternals() {
   }

   public static Snippet withSnippetUsePipelineVertexFormatForGui(Supplier<Snippet> factory, Optional<Boolean> usePipelineVertexFormat) {
      Optional<Boolean> original = SCOPED_SNIPPET_USE_PIPELINE_VERTEX_FORMAT_FOR_GUI.get();

      try {
         SCOPED_SNIPPET_USE_PIPELINE_VERTEX_FORMAT_FOR_GUI.set(usePipelineVertexFormat);
         return factory.get();
      } finally {
         if (original.isEmpty()) {
            SCOPED_SNIPPET_USE_PIPELINE_VERTEX_FORMAT_FOR_GUI.remove();
         } else {
            SCOPED_SNIPPET_USE_PIPELINE_VERTEX_FORMAT_FOR_GUI.set(original);
         }
      }
   }

   public static Optional<Boolean> getScopedUsePipelineVertexFormatForGui() {
      return SCOPED_SNIPPET_USE_PIPELINE_VERTEX_FORMAT_FOR_GUI.get();
   }
}
