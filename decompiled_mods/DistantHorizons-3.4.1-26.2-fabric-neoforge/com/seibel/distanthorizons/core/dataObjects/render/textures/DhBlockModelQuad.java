package com.seibel.distanthorizons.core.dataObjects.render.textures;

import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.util.math.DhVec3f;
import org.jetbrains.annotations.Nullable;

public class DhBlockModelQuad {
   public static final int CORNER_UNITS_PER_BLOCK = 256;
   private static final int CORNER_COUNT = 4;
   private static final int POSITIONS_PER_CORNER = 3;
   private static final int MAX_UNSIGNED_BYTE = 255;
   public final int[] cornerPositions = new int[12];
   public final byte[] cornerUvBytes = new byte[8];
   public final BlockFaceTexture texture;
   @Nullable
   public final EDhDirection cullDirection;
   public final short packedNormal;
   public final EDhDirection shadeDirection;
   public final boolean tinted;
   public final boolean ambientOcclusion;

   private static DhVec3f getNormal(float[] xByVertex, float[] yByVertex, float[] zByVertex) {
      DhVec3f normal = new DhVec3f(xByVertex[2] - xByVertex[0], yByVertex[2] - yByVertex[0], zByVertex[2] - zByVertex[0]);
      normal.crossProduct(new DhVec3f(xByVertex[3] - xByVertex[1], yByVertex[3] - yByVertex[1], zByVertex[3] - zByVertex[1]));
      return normal;
   }

   private static EDhDirection getShadeDirection(DhVec3f normal) {
      float absX = Math.abs(normal.x);
      float absY = Math.abs(normal.y);
      float absZ = Math.abs(normal.z);
      if (absY >= absX && absY >= absZ) {
         return normal.y >= 0.0F ? EDhDirection.UP : EDhDirection.DOWN;
      } else if (absZ >= absX) {
         return normal.z >= 0.0F ? EDhDirection.SOUTH : EDhDirection.NORTH;
      } else {
         return normal.x >= 0.0F ? EDhDirection.EAST : EDhDirection.WEST;
      }
   }

   private static short getPackedNormal(DhVec3f normal) {
      normal.mul(1.0F / (Math.abs(normal.x) + Math.abs(normal.y) + Math.abs(normal.z)));
      float octX = normal.x;
      float octY = normal.y;
      if (normal.z < 0.0F) {
         octX = (1.0F - Math.abs(normal.y)) * (normal.x >= 0.0F ? 1 : -1);
         octY = (1.0F - Math.abs(normal.x)) * (normal.y >= 0.0F ? 1 : -1);
      }

      int encodedX = Math.round((octX * 0.5F + 0.5F) * 255.0F);
      int encodedY = Math.round((octY * 0.5F + 0.5F) * 255.0F);
      return (short)(encodedX | encodedY << 8);
   }

   public DhBlockModelQuad(
      float[] xByVertex,
      float[] yByVertex,
      float[] zByVertex,
      float[] uByVertex,
      float[] vByVertex,
      BlockFaceTexture texture,
      @Nullable EDhDirection cullDirection,
      boolean tinted,
      @Nullable EDhDirection shadeDirectionOverride,
      boolean ambientOcclusion
   ) {
      this.texture = texture;
      this.cullDirection = cullDirection;
      this.tinted = tinted;
      this.ambientOcclusion = ambientOcclusion;

      for (int i = 0; i < 4; i++) {
         this.cornerPositions[i * 3] = Math.round(xByVertex[i] * 256.0F);
         this.cornerPositions[i * 3 + 1] = Math.round(yByVertex[i] * 256.0F);
         this.cornerPositions[i * 3 + 2] = Math.round(zByVertex[i] * 256.0F);
         this.cornerUvBytes[i * 2] = (byte)Math.round(uByVertex[i] * 255.0F);
         this.cornerUvBytes[i * 2 + 1] = (byte)Math.round(vByVertex[i] * 255.0F);
      }

      DhVec3f normal = getNormal(xByVertex, yByVertex, zByVertex);
      this.shadeDirection = shadeDirectionOverride != null ? shadeDirectionOverride : getShadeDirection(normal);
      this.packedNormal = getPackedNormal(normal);
   }

   public DhVec3d getCorner(int corner) {
      int xIndex = corner * 3;
      return new DhVec3d(this.cornerPositions[xIndex], this.cornerPositions[xIndex + 1], this.cornerPositions[xIndex + 2]);
   }

   public boolean isPointOnQuad(DhVec3d point) {
      DhVec3d firstDiagonal = this.getCorner(2);
      firstDiagonal.subtract(this.getCorner(0));
      DhVec3d secondDiagonal = this.getCorner(3);
      secondDiagonal.subtract(this.getCorner(1));
      DhVec3d facing = firstDiagonal.copy();
      facing.crossProduct(secondDiagonal);

      for (int corner = 0; corner < 4; corner++) {
         int nextCorner = (corner + 1) % 4;
         DhVec3d cornerPosition = this.getCorner(corner);
         DhVec3d edge = this.getCorner(nextCorner);
         edge.subtract(cornerPosition);
         DhVec3d toPoint = point.copy();
         toPoint.subtract(cornerPosition);
         DhVec3d edgeCross = edge.copy();
         edgeCross.crossProduct(toPoint);
         if (toPoint.dotProduct(facing) != 0.0 || edgeCross.dotProduct(facing) < 0.0) {
            return false;
         }
      }

      return facing.dotProduct(facing) != 0.0;
   }

   public boolean isInsideNeighborQuad(DhBlockModelQuad neighborQuad, EDhDirection side) {
      for (int corner = 0; corner < 4; corner++) {
         DhVec3d movedCorner = this.getCorner(corner);
         movedCorner.add(-side.normal.x * 256, -side.normal.y * 256, -side.normal.z * 256);
         if (!neighborQuad.isPointOnQuad(movedCorner)) {
            return false;
         }
      }

      return true;
   }
}
