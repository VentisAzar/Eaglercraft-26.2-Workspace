package com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding;

import com.seibel.distanthorizons.core.dataObjects.render.ColumnRenderSource;
import com.seibel.distanthorizons.core.dataObjects.render.textures.BlockRenderSet;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import org.jetbrains.annotations.Nullable;

public class AdjacentColumnSets {
   private final ColumnRenderSource[] renderSources = new ColumnRenderSource[EDhDirection.CARDINAL_COMPASS.length];
   private final BlockRenderSet[][] setsByPaletteIndex = new BlockRenderSet[EDhDirection.CARDINAL_COMPASS.length][];
   private final int[] relXs = new int[EDhDirection.CARDINAL_COMPASS.length];
   private final int[] relZs = new int[EDhDirection.CARDINAL_COMPASS.length];

   public void clear(EDhDirection direction) {
      this.setsByPaletteIndex[direction.compassIndex] = null;
   }

   public void set(EDhDirection direction, ColumnRenderSource renderSource, BlockRenderSet @Nullable [] setsByPaletteIndex, int relX, int relZ) {
      this.renderSources[direction.compassIndex] = renderSource;
      this.setsByPaletteIndex[direction.compassIndex] = setsByPaletteIndex;
      this.relXs[direction.compassIndex] = relX;
      this.relZs[direction.compassIndex] = relZ;
   }

   @Nullable
   public BlockRenderSet getDataPointRenderSet(EDhDirection direction, int index) {
      int compassIndex = direction.compassIndex;
      return ColumnRenderBufferBuilder.getDataPointRenderSet(
         this.setsByPaletteIndex[compassIndex], this.renderSources[compassIndex], this.relXs[compassIndex], this.relZs[compassIndex], index
      );
   }
}
