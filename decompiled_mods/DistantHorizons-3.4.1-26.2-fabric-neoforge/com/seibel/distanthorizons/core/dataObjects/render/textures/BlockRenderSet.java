package com.seibel.distanthorizons.core.dataObjects.render.textures;

import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import org.jetbrains.annotations.Nullable;

public class BlockRenderSet {
   public static final int USE_LOD_COLOR = 0;
   public final short[] faceTileIds;
   public final int[] faceColors;
   public final DhBlockModelQuad[] modelQuads;
   public final short[] modelQuadTileIds;
   public final int[] modelQuadColors;
   @Nullable
   public final IBlockStateWrapper blockState;
   private final SideShape[] sideShapes = new SideShape[EDhDirection.ALL.length];
   public final boolean isFlatNearSide;

   private static boolean calculateIsFlatNearSide(DhBlockModelQuad[] modelQuads) {
      if (modelQuads.length == 0) {
         return false;
      }

      int unitsPerBlock = 256;
      int maxDistance256 = unitsPerBlock / 16;

      for (int axis = 0; axis < 3; axis++) {
         int position256 = modelQuads[0].cornerPositions[axis];
         boolean isFlat = true;

         for (DhBlockModelQuad quad : modelQuads) {
            for (int i = 0; i < 4; i++) {
               if (quad.cornerPositions[i * 3 + axis] != position256) {
                  isFlat = false;
               }
            }
         }

         if (isFlat && (position256 > 0 && position256 < maxDistance256 || position256 > unitsPerBlock - maxDistance256 && position256 < unitsPerBlock)) {
            return true;
         }
      }

      return false;
   }

   public BlockRenderSet() {
      this(new short[6], new int[6], new DhBlockModelQuad[0], new short[0], new int[0], null);
   }

   public BlockRenderSet(
      short[] faceTileIds,
      int[] faceColors,
      DhBlockModelQuad[] modelQuads,
      short[] modelQuadTileIds,
      int[] modelQuadColors,
      @Nullable IBlockStateWrapper blockState
   ) {
      this.faceTileIds = faceTileIds;
      this.faceColors = faceColors;
      this.modelQuads = modelQuads;
      this.modelQuadTileIds = modelQuadTileIds;
      this.modelQuadColors = modelQuadColors;
      this.blockState = blockState;

      for (EDhDirection side : EDhDirection.ALL) {
         this.sideShapes[side.faceIndex] = SideShape.getSideShape(modelQuads, side);
      }

      this.isFlatNearSide = calculateIsFlatNearSide(modelQuads);
   }

   @Nullable
   public SideShape getSideShape(EDhDirection side) {
      return this.sideShapes[side.faceIndex];
   }

   public boolean isSideHiddenBy(BlockRenderSet neighbor, EDhDirection side) {
      SideShape shape = this.sideShapes[side.faceIndex];
      SideShape neighborShape = neighbor.sideShapes[side.opposite().faceIndex];
      return shape != null && neighborShape != null ? shape.isHiddenBy(neighborShape) : false;
   }
}
