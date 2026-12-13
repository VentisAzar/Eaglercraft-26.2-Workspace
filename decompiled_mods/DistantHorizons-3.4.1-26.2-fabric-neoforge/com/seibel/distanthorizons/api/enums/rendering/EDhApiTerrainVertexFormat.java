package com.seibel.distanthorizons.api.enums.rendering;

public enum EDhApiTerrainVertexFormat {
   POS_META_COLOR_MATERIAL_NORMAL_TEXTURE(16),
   POS_META_COLOR_MATERIAL_NORMAL_TEXTURE_OFFSET(24);

   public final int bytesPerVertex;

   EDhApiTerrainVertexFormat(int bytesPerVertex) {
      this.bytesPerVertex = bytesPerVertex;
      if (this.bytesPerVertex % 4 != 0) {
         throw new UnsupportedOperationException("Vertex Formats must be multiples of 4.");
      }
   }
}
