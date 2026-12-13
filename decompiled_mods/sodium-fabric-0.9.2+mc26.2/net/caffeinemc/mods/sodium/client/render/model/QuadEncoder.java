package net.caffeinemc.mods.sodium.client.render.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.math.MatrixHelper;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.util.NormI8;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.common.EntityVertex;
import net.caffeinemc.mods.sodium.client.render.vertex.VertexConsumerUtils;
import org.joml.Math;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

public class QuadEncoder {
   public static void writeQuadVertices(
      MutableQuadViewImpl quad, VertexConsumer vertexConsumer, int overlay, Matrix4f matPosition, boolean trustedNormals, Matrix3f matNormal
   ) {
      VertexBufferWriter writer = VertexConsumerUtils.convertOrLog(vertexConsumer);
      if (writer != null) {
         writeQuadVertices(quad, writer, overlay, matPosition, trustedNormals, matNormal);
      } else {
         writeQuadVerticesSlow(quad, vertexConsumer, overlay, matPosition, trustedNormals, matNormal);
      }
   }

   public static void writeQuadVertices(
      MutableQuadViewImpl quad, VertexBufferWriter writer, int overlay, Matrix4f matPosition, boolean trustedNormals, Matrix3f matNormal
   ) {
      MemoryStack stack = MemoryStack.stackPush();

      try {
         long buffer = stack.nmalloc(144);
         long ptr = buffer;
         boolean useNormals = quad.hasVertexNormals();
         int normal = 0;
         if (useNormals) {
            quad.populateMissingNormals();
         } else {
            normal = MatrixHelper.transformNormal(matNormal, trustedNormals, quad.packedFaceNormal());
         }

         for (int i = 0; i < 4; i++) {
            float x = quad.getX(i);
            float y = quad.getY(i);
            float z = quad.getZ(i);
            float xt = MatrixHelper.transformPositionX(matPosition, x, y, z);
            float yt = MatrixHelper.transformPositionY(matPosition, x, y, z);
            float zt = MatrixHelper.transformPositionZ(matPosition, x, y, z);
            if (useNormals) {
               normal = MatrixHelper.transformNormal(matNormal, trustedNormals, quad.packedNormal(i));
            }

            EntityVertex.write(ptr, xt, yt, zt, ColorARGB.toABGR(quad.baseColor(i)), quad.getTexU(i), quad.getTexV(i), overlay, quad.getLight(i), normal);
            ptr += 36L;
         }

         writer.push(stack, buffer, 4, EntityVertex.FORMAT);
      } catch (Throwable var21) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var20) {
               var21.addSuppressed(var20);
            }
         }

         throw var21;
      }

      if (stack != null) {
         stack.close();
      }
   }

   private static void writeQuadVerticesSlow(
      MutableQuadViewImpl quad, VertexConsumer vertexConsumer, int overlay, Matrix4f matPosition, boolean trustedNormals, Matrix3f matNormal
   ) {
      boolean useNormals = quad.hasVertexNormals();
      float nxt = 0.0F;
      float nyt = 0.0F;
      float nzt = 0.0F;
      if (useNormals) {
         quad.populateMissingNormals();
      } else {
         Vector3f faceNormal = quad.faceNormal();
         float nx = faceNormal.x;
         float ny = faceNormal.y;
         float nz = faceNormal.z;
         nxt = MatrixHelper.transformNormalX(matNormal, nx, ny, nz);
         nyt = MatrixHelper.transformNormalY(matNormal, nx, ny, nz);
         nzt = MatrixHelper.transformNormalZ(matNormal, nx, ny, nz);
         if (!trustedNormals) {
            float scalar = Math.invsqrt(Math.fma(nxt, nxt, Math.fma(nyt, nyt, nzt * nzt)));
            nxt *= scalar;
            nyt *= scalar;
            nzt *= scalar;
         }
      }

      for (int i = 0; i < 4; i++) {
         float x = quad.getX(i);
         float y = quad.getY(i);
         float z = quad.getZ(i);
         float xt = MatrixHelper.transformPositionX(matPosition, x, y, z);
         float yt = MatrixHelper.transformPositionY(matPosition, x, y, z);
         float zt = MatrixHelper.transformPositionZ(matPosition, x, y, z);
         vertexConsumer.addVertex(xt, yt, zt);
         vertexConsumer.setColor(quad.baseColor(i));
         vertexConsumer.setUv(quad.getTexU(i), quad.getTexV(i));
         vertexConsumer.setOverlay(overlay);
         vertexConsumer.setLight(quad.getLight(i));
         if (useNormals) {
            int packedNormal = quad.packedNormal(i);
            float nx = NormI8.unpackX(packedNormal);
            float ny = NormI8.unpackY(packedNormal);
            float nz = NormI8.unpackZ(packedNormal);
            nxt = MatrixHelper.transformNormalX(matNormal, nx, ny, nz);
            nyt = MatrixHelper.transformNormalY(matNormal, nx, ny, nz);
            nzt = MatrixHelper.transformNormalZ(matNormal, nx, ny, nz);
            if (!trustedNormals) {
               float scalar = Math.invsqrt(Math.fma(nxt, nxt, Math.fma(nyt, nyt, nzt * nzt)));
               nxt *= scalar;
               nyt *= scalar;
               nzt *= scalar;
            }
         }

         vertexConsumer.setNormal(nxt, nyt, nzt);
      }
   }
}
