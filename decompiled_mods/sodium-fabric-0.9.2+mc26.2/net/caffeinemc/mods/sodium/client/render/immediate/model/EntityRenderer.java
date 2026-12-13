package net.caffeinemc.mods.sodium.client.render.immediate.model;

import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.caffeinemc.mods.sodium.api.math.MatrixHelper;
import net.caffeinemc.mods.sodium.api.memory.MemoryIntrinsics;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.common.EntityVertex;
import net.caffeinemc.mods.sodium.client.util.Int2;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public class EntityRenderer {
   private static final Matrix3f prevNormalMatrix = new Matrix3f();
   private static final int VERTEX_BUFFER_BYTES = 864;
   private static final long[] CUBE_VERTEX_XY = new long[8];
   private static final long[] CUBE_VERTEX_ZW = new long[8];
   private static final int[] CUBE_FACE_NORMAL = new int[6];

   public static void renderCuboid(Pose matrices, VertexBufferWriter writer, ModelCuboid cuboid, int light, int overlay, int color) {
      prepareVertices(matrices, cuboid, color);
      prepareNormalsIfChanged(matrices);
      MemoryStack stack = MemoryStack.stackPush();

      try {
         long vertexBuffer = stack.nmalloc(64, 864);
         int vertexCount = emitQuads(vertexBuffer, cuboid, overlay, light);
         if (vertexCount > 0) {
            writer.push(stack, vertexBuffer, vertexCount, EntityVertex.FORMAT);
         }
      } catch (Throwable var11) {
         if (stack != null) {
            try {
               stack.close();
            } catch (Throwable var10) {
               var11.addSuppressed(var10);
            }
         }

         throw var11;
      }

      if (stack != null) {
         stack.close();
      }
   }

   private static int emitQuads(long buffer, ModelCuboid cuboid, int overlay, int light) {
      long packedOverlayLight = Int2.pack(overlay, light);
      long ptr = buffer;
      int[] normals = cuboid.normals;
      int[] positions = cuboid.positions;
      long[] textures = cuboid.textures;
      int vertexCount = 0;

      for (int faceIndex = 0; faceIndex < 6; faceIndex++) {
         if (cuboid.shouldDrawFace(faceIndex)) {
            int elementOffset = faceIndex * 4;
            int packedNormal = CUBE_FACE_NORMAL[normals[faceIndex]];
            ptr = writeVertex(ptr, positions[elementOffset + 0], textures[elementOffset + 0], packedOverlayLight, packedNormal);
            ptr = writeVertex(ptr, positions[elementOffset + 1], textures[elementOffset + 1], packedOverlayLight, packedNormal);
            ptr = writeVertex(ptr, positions[elementOffset + 2], textures[elementOffset + 2], packedOverlayLight, packedNormal);
            ptr = writeVertex(ptr, positions[elementOffset + 3], textures[elementOffset + 3], packedOverlayLight, packedNormal);
            vertexCount += 4;
         }
      }

      return vertexCount;
   }

   private static long writeVertex(long ptr, int vertexIndex, long packedUv, long packedOverlayLight, int packedNormal) {
      MemoryIntrinsics.putLong(ptr + 0L, CUBE_VERTEX_XY[vertexIndex]);
      MemoryIntrinsics.putLong(ptr + 8L, CUBE_VERTEX_ZW[vertexIndex]);
      MemoryIntrinsics.putLong(ptr + 16L, packedUv);
      MemoryIntrinsics.putLong(ptr + 24L, packedOverlayLight);
      MemoryIntrinsics.putInt(ptr + 32L, packedNormal);
      return ptr + 36L;
   }

   private static void prepareVertices(Pose matrices, ModelCuboid cuboid, int color) {
      Matrix4f pose = matrices.pose();
      float vxx = pose.m00() * cuboid.sizeX;
      float vxy = pose.m01() * cuboid.sizeX;
      float vxz = pose.m02() * cuboid.sizeX;
      float vyx = pose.m10() * cuboid.sizeY;
      float vyy = pose.m11() * cuboid.sizeY;
      float vyz = pose.m12() * cuboid.sizeY;
      float vzx = pose.m20() * cuboid.sizeZ;
      float vzy = pose.m21() * cuboid.sizeZ;
      float vzz = pose.m22() * cuboid.sizeZ;
      float c000x = MatrixHelper.transformPositionX(pose, cuboid.originX, cuboid.originY, cuboid.originZ);
      float c000y = MatrixHelper.transformPositionY(pose, cuboid.originX, cuboid.originY, cuboid.originZ);
      float c000z = MatrixHelper.transformPositionZ(pose, cuboid.originX, cuboid.originY, cuboid.originZ);
      setVertex(0, c000x, c000y, c000z, color);
      float c100x = c000x + vxx;
      float c100y = c000y + vxy;
      float c100z = c000z + vxz;
      setVertex(1, c100x, c100y, c100z, color);
      float c110x = c100x + vyx;
      float c110y = c100y + vyy;
      float c110z = c100z + vyz;
      setVertex(2, c110x, c110y, c110z, color);
      float c010x = c000x + vyx;
      float c010y = c000y + vyy;
      float c010z = c000z + vyz;
      setVertex(3, c010x, c010y, c010z, color);
      float c001x = c000x + vzx;
      float c001y = c000y + vzy;
      float c001z = c000z + vzz;
      setVertex(4, c001x, c001y, c001z, color);
      float c101x = c100x + vzx;
      float c101y = c100y + vzy;
      float c101z = c100z + vzz;
      setVertex(5, c101x, c101y, c101z, color);
      float c111x = c110x + vzx;
      float c111y = c110y + vzy;
      float c111z = c110z + vzz;
      setVertex(6, c111x, c111y, c111z, color);
      float c011x = c010x + vzx;
      float c011y = c010y + vzy;
      float c011z = c010z + vzz;
      setVertex(7, c011x, c011y, c011z, color);
   }

   private static void setVertex(int vertexIndex, float x, float y, float z, int color) {
      CUBE_VERTEX_XY[vertexIndex] = Int2.pack(Float.floatToRawIntBits(x), Float.floatToRawIntBits(y));
      CUBE_VERTEX_ZW[vertexIndex] = Int2.pack(Float.floatToRawIntBits(z), color);
   }

   private static void prepareNormalsIfChanged(Pose matrices) {
      if (!matrices.normal().equals(prevNormalMatrix)) {
         CUBE_FACE_NORMAL[0] = MatrixHelper.transformNormal(matrices.normal(), matrices.trustedNormals, Direction.DOWN);
         CUBE_FACE_NORMAL[1] = MatrixHelper.transformNormal(matrices.normal(), matrices.trustedNormals, Direction.UP);
         CUBE_FACE_NORMAL[3] = MatrixHelper.transformNormal(matrices.normal(), matrices.trustedNormals, Direction.NORTH);
         CUBE_FACE_NORMAL[5] = MatrixHelper.transformNormal(matrices.normal(), matrices.trustedNormals, Direction.SOUTH);
         CUBE_FACE_NORMAL[4] = MatrixHelper.transformNormal(matrices.normal(), matrices.trustedNormals, Direction.WEST);
         CUBE_FACE_NORMAL[2] = MatrixHelper.transformNormal(matrices.normal(), matrices.trustedNormals, Direction.EAST);
         prevNormalMatrix.set(matrices.normal());
      }
   }
}
