package com.geckolib.cache.model.cuboid;

import com.geckolib.cache.model.GeoQuad;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

public record GeoCube(@Nullable GeoQuad[] quads, Vec3 pivot, Vec3 rotation, Vec3 size) {
   public void render(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int renderColor) {
      this.translateToPivotPoint(poseStack);
      this.rotate(poseStack);
      this.translateAwayFromPivotPoint(poseStack);
      Matrix3f normalisedPoseState = poseStack.last().normal();
      Matrix4f poseState = poseStack.last().pose();

      for (GeoQuad quad : this.quads) {
         if (quad != null) {
            Vector3f normal = normalisedPoseState.transform(quad.normalVec());
            RenderUtil.fixInvertedFlatCube(this, normal);
            quad.render(poseState, normal, vertexConsumer, packedLight, packedOverlay, renderColor);
         }
      }
   }

   public void rotate(PoseStack poseStack) {
      RenderUtil.optionalRotateZYX(poseStack, this.rotation.z, this.rotation.y, this.rotation.x);
   }

   public void translateToPivotPoint(PoseStack poseStack) {
      poseStack.translate(this.pivot().x() / 16.0, this.pivot().y() / 16.0, this.pivot().z() / 16.0);
   }

   public void translateAwayFromPivotPoint(PoseStack poseStack) {
      poseStack.translate(-this.pivot().x() / 16.0, -this.pivot().y() / 16.0, -this.pivot().z() / 16.0);
   }
}
