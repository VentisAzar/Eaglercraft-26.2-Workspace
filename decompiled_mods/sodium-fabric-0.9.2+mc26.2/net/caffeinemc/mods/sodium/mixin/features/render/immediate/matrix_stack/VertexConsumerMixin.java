package net.caffeinemc.mods.sodium.mixin.features.render.immediate.matrix_stack;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import net.caffeinemc.mods.sodium.api.math.MatrixHelper;
import org.joml.Math;
import org.joml.Matrix3f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(VertexConsumer.class)
public interface VertexConsumerMixin {
   @Shadow
   VertexConsumer setNormal(float var1, float var2, float var3);

   @Shadow
   VertexConsumer addVertex(float var1, float var2, float var3);

   @Overwrite
   default VertexConsumer addVertex(Matrix4fc matrix, float x, float y, float z) {
      float xt = MatrixHelper.transformPositionX(matrix, x, y, z);
      float yt = MatrixHelper.transformPositionY(matrix, x, y, z);
      float zt = MatrixHelper.transformPositionZ(matrix, x, y, z);
      return this.addVertex(xt, yt, zt);
   }

   @Overwrite
   default VertexConsumer setNormal(Pose pose, float x, float y, float z) {
      Matrix3f matrix = pose.normal();
      float xt = MatrixHelper.transformNormalX(matrix, x, y, z);
      float yt = MatrixHelper.transformNormalY(matrix, x, y, z);
      float zt = MatrixHelper.transformNormalZ(matrix, x, y, z);
      if (!pose.trustedNormals) {
         float scalar = Math.invsqrt(Math.fma(xt, xt, Math.fma(yt, yt, zt * zt)));
         xt *= scalar;
         yt *= scalar;
         zt *= scalar;
      }

      return this.setNormal(xt, yt, zt);
   }
}
