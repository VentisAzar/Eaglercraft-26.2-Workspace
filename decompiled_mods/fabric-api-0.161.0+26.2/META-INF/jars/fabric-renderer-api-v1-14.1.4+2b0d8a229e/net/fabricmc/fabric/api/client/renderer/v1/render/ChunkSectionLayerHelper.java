package net.fabricmc.fabric.api.client.renderer.v1.render;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public final class ChunkSectionLayerHelper {
   private ChunkSectionLayerHelper() {
   }

   public static RenderType getMovingBlockRenderType(ChunkSectionLayer layer) {
      return switch (layer) {
         case SOLID -> RenderTypes.solidMovingBlock();
         case CUTOUT -> RenderTypes.cutoutMovingBlock();
         case TRANSLUCENT -> RenderTypes.translucentMovingBlock();
         default -> throw new MatchException(null, null);
      };
   }

   public static RenderType getRenderType(boolean translucent) {
      return translucent ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockItemSheet();
   }
}
