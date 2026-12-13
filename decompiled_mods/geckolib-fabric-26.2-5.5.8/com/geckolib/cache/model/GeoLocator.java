package com.geckolib.cache.model;

import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class GeoLocator {
   protected GeoBone parent;
   protected String name;
   protected float offsetX;
   protected float offsetY;
   protected float offsetZ;
   protected float rotX;
   protected float rotY;
   protected float rotZ;
   @Internal
   public RenderPassInfo.BonePositionListener @Nullable [] positionListeners = null;

   public GeoLocator(GeoBone parent, String name, float offsetX, float offsetY, float offsetZ, float rotX, float rotY, float rotZ) {
      this.parent = parent;
      this.name = name;
      this.offsetX = offsetX;
      this.offsetY = offsetY;
      this.offsetZ = offsetZ;
      this.rotX = rotX;
      this.rotY = rotY;
      this.rotZ = rotZ;
   }

   public GeoBone parent() {
      return this.parent;
   }

   public String name() {
      return this.name;
   }

   public float offsetX() {
      return this.offsetX;
   }

   public float offsetY() {
      return this.offsetY;
   }

   public float offsetZ() {
      return this.offsetZ;
   }

   public float rotX() {
      return this.rotX;
   }

   public float rotY() {
      return this.rotY;
   }

   public float rotZ() {
      return this.rotZ;
   }

   @Internal
   public void updatePositionListeners(PoseStack poseStack, RenderPassInfo<?> renderPassInfo) {
      if (this.positionListeners != null) {
         poseStack.pushPose();
         this.parent.translateAwayFromPivotPoint(poseStack);
         poseStack.translate(this.offsetX / 16.0F, this.offsetY / 16.0F, this.offsetZ / 16.0F);
         RenderUtil.optionalRotateZYX(poseStack, this.rotZ, this.rotY, this.rotX);
         RenderUtil.providePositionsToListeners(poseStack, renderPassInfo, this.positionListeners);
         poseStack.popPose();
      }
   }
}
