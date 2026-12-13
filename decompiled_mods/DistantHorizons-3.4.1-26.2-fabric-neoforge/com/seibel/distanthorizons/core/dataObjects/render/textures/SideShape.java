package com.seibel.distanthorizons.core.dataObjects.render.textures;

import com.seibel.distanthorizons.core.dataObjects.render.bufferBuilding.LodQuadBuilder;
import com.seibel.distanthorizons.core.enums.EDhDirection;
import com.seibel.distanthorizons.coreapi.util.ColorUtil;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

public class SideShape {
   private static final ConcurrentHashMap<BlockRenderRegistry.ContentKey, SideShape> SHAPE_BY_CONTENT = new ConcurrentHashMap<>();
   private final EDhDirection side;
   private final DhBlockModelQuad[] quads;
   @Nullable
   public final DhBlockModelQuad uncoveredFacePiece;
   private final ConcurrentHashMap<SideShape, Boolean> hiddenByNeighborShape = new ConcurrentHashMap<>();

   private static DhBlockModelQuad createFacePiece(EDhDirection side, int minU, int minV, int maxU, int maxV) {
      float edge = side.axisDirection == EDhDirection.AxisDirection.POSITIVE ? 1.0F : 0.0F;
      float[] xByVertex = new float[4];
      float[] yByVertex = new float[4];
      float[] zByVertex = new float[4];
      float[] uByVertex = new float[4];
      float[] vByVertex = new float[4];

      for (int i = 0; i < 4; i++) {
         int[] corner = LodQuadBuilder.DIRECTION_VERTEX_IBO_QUAD[side.faceIndex][i];
         float u = (corner[0] == 1 ? maxU : minU) / 256.0F;
         float v = (corner[1] == 1 ? maxV : minV) / 256.0F;
         xByVertex[i] = side.axis == EDhDirection.Axis.X ? edge : u;
         yByVertex[i] = v;
         zByVertex[i] = side.axis == EDhDirection.Axis.X ? u : edge;
         uByVertex[i] = side != EDhDirection.NORTH && side != EDhDirection.EAST ? u : 1.0F - u;
         vByVertex[i] = 1.0F - v;
      }

      return new DhBlockModelQuad(
         xByVertex, yByVertex, zByVertex, uByVertex, vByVertex, BlockFaceTexture.createSolidColor(ColorUtil.INVISIBLE), side, false, null, true
      );
   }

   @Nullable
   private static DhBlockModelQuad getUncoveredFacePiece(EDhDirection side, DhBlockModelQuad[] quads) {
      int uIndex = side.axis == EDhDirection.Axis.X ? 2 : 0;
      int minU = 0;
      int minV = 0;
      int maxU = 256;
      int maxV = 256;

      for (DhBlockModelQuad quad : quads) {
         if (!quad.texture.hasClearPixels()) {
            int[] corners = quad.cornerPositions;
            int quadMinU = Math.min(corners[uIndex], corners[6 + uIndex]);
            int quadMaxU = Math.max(corners[uIndex], corners[6 + uIndex]);
            int quadMinV = Math.min(corners[1], corners[7]);
            int quadMaxV = Math.max(corners[1], corners[7]);
            if (quadMinU <= minU && quadMaxU >= maxU) {
               minV = quadMinV <= minV ? Math.max(minV, quadMaxV) : minV;
               maxV = quadMaxV >= maxV ? Math.min(maxV, quadMinV) : maxV;
            } else if (quadMinV <= minV && quadMaxV >= maxV) {
               minU = quadMinU <= minU ? Math.max(minU, quadMaxU) : minU;
               maxU = quadMaxU >= maxU ? Math.min(maxU, quadMinU) : maxU;
            }
         }
      }

      return minU < maxU && minV < maxV ? createFacePiece(side, minU, minV, maxU, maxV) : null;
   }

   private SideShape(EDhDirection side, DhBlockModelQuad[] quads) {
      this.side = side;
      this.quads = quads;
      this.uncoveredFacePiece = side.axis.isHorizontal() ? getUncoveredFacePiece(side, quads) : null;
   }

   @Nullable
   public static SideShape getSideShape(DhBlockModelQuad[] modelQuads, EDhDirection side) {
      ArrayList<DhBlockModelQuad> sideQuads = new ArrayList<>();

      for (DhBlockModelQuad quad : modelQuads) {
         if (quad.cullDirection == side) {
            sideQuads.add(quad);
         }
      }

      if (sideQuads.isEmpty()) {
         return null;
      }

      int byteCount = 1;

      for (DhBlockModelQuad quad : sideQuads) {
         byteCount += quad.cornerPositions.length * 4 + 1;
      }

      ByteBuffer buffer = ByteBuffer.allocate(byteCount);
      buffer.put((byte)side.faceIndex);

      for (DhBlockModelQuad quad : sideQuads) {
         for (int position : quad.cornerPositions) {
            buffer.putInt(position);
         }

         buffer.put((byte)(quad.texture.hasClearPixels() ? 0 : 1));
      }

      BlockRenderRegistry.ContentKey contentKey = new BlockRenderRegistry.ContentKey(buffer.array());
      return SHAPE_BY_CONTENT.computeIfAbsent(contentKey, newKey -> new SideShape(side, sideQuads.toArray(new DhBlockModelQuad[0])));
   }

   private boolean calculateHiddenBy(SideShape neighborShape) {
      for (DhBlockModelQuad quad : this.quads) {
         boolean quadHidden = false;

         for (DhBlockModelQuad neighborQuad : neighborShape.quads) {
            if (quad.isInsideNeighborQuad(neighborQuad, this.side) && !neighborQuad.texture.hasClearPixels()) {
               quadHidden = true;
               break;
            }
         }

         if (!quadHidden) {
            return false;
         }
      }

      return true;
   }

   public boolean isHiddenBy(SideShape neighborShape) {
      return this.hiddenByNeighborShape.computeIfAbsent(neighborShape, this::calculateHiddenBy);
   }
}
