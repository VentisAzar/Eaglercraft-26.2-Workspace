package com.geckolib.cache.model;

import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.util.MiscUtil;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public abstract class GeoBone {
   protected final @Nullable GeoBone parent;
   protected final String name;
   protected final GeoBone[] children;
   protected final GeoLocator[] locators;
   protected final float pivotX;
   protected final float pivotY;
   protected final float pivotZ;
   protected final float baseRotX;
   protected final float baseRotY;
   protected final float baseRotZ;
   @Internal
   public @Nullable BoneSnapshot frameSnapshot = null;
   @Internal
   public RenderPassInfo.BonePositionListener @Nullable [] positionListeners = null;

   protected GeoBone(
      @Nullable GeoBone parent,
      String name,
      GeoBone[] children,
      GeoLocator[] locators,
      float pivotX,
      float pivotY,
      float pivotZ,
      float rotX,
      float rotY,
      float rotZ
   ) {
      this.parent = parent;
      this.name = name;
      this.children = children;
      this.locators = locators;
      this.pivotX = pivotX;
      this.pivotY = pivotY;
      this.pivotZ = pivotZ;
      this.baseRotX = rotX;
      this.baseRotY = rotY;
      this.baseRotZ = rotZ;
   }

   public @Nullable GeoBone parent() {
      return this.parent;
   }

   public String name() {
      return this.name;
   }

   public GeoBone[] children() {
      return this.children;
   }

   public GeoLocator[] locators() {
      return this.locators;
   }

   public float pivotX() {
      return this.pivotX;
   }

   public float pivotY() {
      return this.pivotY;
   }

   public float pivotZ() {
      return this.pivotZ;
   }

   public float baseRotX() {
      return this.baseRotX;
   }

   public float baseRotY() {
      return this.baseRotY;
   }

   public float baseRotZ() {
      return this.baseRotZ;
   }

   public abstract <R extends GeoRenderState> void render(RenderPassInfo<R> var1, PoseStack var2, VertexConsumer var3, int var4, int var5, int var6);

   public void renderChildren(
      RenderPassInfo<?> renderPassInfo, PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int renderColor
   ) {
      if (this.frameSnapshot == null || !this.frameSnapshot.areChildrenHidden()) {
         for (GeoBone child : this.children) {
            poseStack.pushPose();
            RenderUtil.prepMatrixForBoneAndUpdateListeners(poseStack, child, renderPassInfo);
            child.render(renderPassInfo, poseStack, vertexConsumer, packedLight, packedOverlay, renderColor);
            child.renderChildren(renderPassInfo, poseStack, vertexConsumer, packedLight, packedOverlay, renderColor);
            poseStack.popPose();
         }
      }
   }

   public <R extends GeoRenderState> void positionAndRender(
      RenderPassInfo<R> renderPassInfo, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int renderColor
   ) {
      PoseStack poseStack = renderPassInfo.poseStack();
      poseStack.pushPose();
      RenderUtil.prepMatrixForBoneAndUpdateListeners(poseStack, this, renderPassInfo);
      this.render(renderPassInfo, poseStack, vertexConsumer, packedLight, packedOverlay, renderColor);
      this.renderChildren(renderPassInfo, poseStack, vertexConsumer, packedLight, packedOverlay, renderColor);
      poseStack.popPose();
   }

   public void translateToPivotPoint(PoseStack poseStack) {
      poseStack.translate(this.pivotX() / 16.0F, this.pivotY() / 16.0F, this.pivotZ() / 16.0F);
   }

   public void translateAwayFromPivotPoint(PoseStack poseStack) {
      poseStack.translate(-this.pivotX() / 16.0F, -this.pivotY() / 16.0F, -this.pivotZ() / 16.0F);
   }

   @Internal
   public void updateBonePositionListeners(PoseStack poseStack, RenderPassInfo<?> renderPassInfo) {
      if (this.positionListeners != null) {
         RenderUtil.providePositionsToListeners(poseStack, renderPassInfo, this.positionListeners);
      }

      for (GeoLocator locator : this.locators) {
         locator.updatePositionListeners(poseStack, renderPassInfo);
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (obj != null && this.getClass() == obj.getClass()) {
         GeoBone other = (GeoBone)obj;
         if (this.parent != other.parent) {
            return false;
         } else if (!this.name.equals(other.name)) {
            return false;
         } else {
            return MiscUtil.areFloatsEqual(this.pivotX, other.pivotX)
                  && MiscUtil.areFloatsEqual(this.pivotY, other.pivotY)
                  && MiscUtil.areFloatsEqual(this.pivotZ, other.pivotZ)
               ? Arrays.equals(this.children, other.children)
               : false;
         }
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.parent == null ? "" : this.parent, this.name, Arrays.hashCode(this.children), this.pivotX, this.pivotY, this.pivotZ);
   }
}
