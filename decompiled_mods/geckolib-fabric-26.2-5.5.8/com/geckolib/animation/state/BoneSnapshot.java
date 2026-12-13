package com.geckolib.animation.state;

import com.geckolib.cache.model.GeoBone;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import org.jetbrains.annotations.ApiStatus.Internal;

public class BoneSnapshot {
   private final GeoBone bone;
   private float scaleX = 1.0F;
   private float scaleY = 1.0F;
   private float scaleZ = 1.0F;
   private float translateX;
   private float translateY;
   private float translateZ;
   private float rotX;
   private float rotY;
   private float rotZ;
   private boolean skipRender = false;
   private boolean skipChildrenRender = false;

   protected BoneSnapshot(GeoBone bone) {
      this.bone = bone;
   }

   public static BoneSnapshot create(GeoBone bone) {
      return new BoneSnapshot(bone);
   }

   public GeoBone getBone() {
      return this.bone;
   }

   public float getScaleX() {
      return this.scaleX;
   }

   public float getScaleY() {
      return this.scaleY;
   }

   public float getScaleZ() {
      return this.scaleZ;
   }

   public float getTranslateX() {
      return this.translateX;
   }

   public float getTranslateY() {
      return this.translateY;
   }

   public float getTranslateZ() {
      return this.translateZ;
   }

   public float getRotX() {
      return this.rotX;
   }

   public float getRotY() {
      return this.rotY;
   }

   public float getRotZ() {
      return this.rotZ;
   }

   public boolean isHidden() {
      return this.skipRender;
   }

   public boolean areChildrenHidden() {
      return this.skipChildrenRender;
   }

   public boolean hasTranslation() {
      return this.translateX != 0.0F || this.translateY != 0.0F || this.translateZ != 0.0F;
   }

   public boolean hasRotation() {
      return this.rotX != 0.0F || this.rotY != 0.0F || this.rotZ != 0.0F;
   }

   public boolean hasScale() {
      return this.scaleX != 1.0F || this.scaleY != 1.0F || this.scaleZ != 1.0F;
   }

   public BoneSnapshot setScale(float x, float y, float z) {
      this.scaleX = x;
      this.scaleY = y;
      this.scaleZ = z;
      return this;
   }

   public BoneSnapshot setScaleX(float value) {
      this.scaleX = value;
      return this;
   }

   public BoneSnapshot setScaleY(float value) {
      this.scaleY = value;
      return this;
   }

   public BoneSnapshot setScaleZ(float value) {
      this.scaleZ = value;
      return this;
   }

   public BoneSnapshot setTranslation(float x, float y, float z) {
      this.translateX = x;
      this.translateY = y;
      this.translateZ = z;
      return this;
   }

   public BoneSnapshot setTranslateX(float value) {
      this.translateX = value;
      return this;
   }

   public BoneSnapshot setTranslateY(float value) {
      this.translateY = value;
      return this;
   }

   public BoneSnapshot setTranslateZ(float value) {
      this.translateZ = value;
      return this;
   }

   public BoneSnapshot setRotation(float x, float y, float z) {
      this.rotX = x;
      this.rotY = y;
      this.rotZ = z;
      return this;
   }

   public BoneSnapshot setRotX(float value) {
      this.rotX = value;
      return this;
   }

   public BoneSnapshot setRotY(float value) {
      this.rotY = value;
      return this;
   }

   public BoneSnapshot setRotZ(float value) {
      this.rotZ = value;
      return this;
   }

   public BoneSnapshot skipRender(boolean shouldSkip) {
      this.skipRender = shouldSkip;
      return this;
   }

   public BoneSnapshot skipChildrenRender(boolean shouldSkip) {
      this.skipChildrenRender = shouldSkip;
      return this;
   }

   public void scale(PoseStack poseStack) {
      if (this.hasScale()) {
         poseStack.scale(this.getScaleX(), this.getScaleY(), this.getScaleZ());
      }
   }

   public void rotate(PoseStack poseStack) {
      RenderUtil.optionalRotateZYX(poseStack, this.getRotZ(), this.getRotY(), this.getRotX());
   }

   public void translate(PoseStack poseStack) {
      if (this.hasTranslation()) {
         poseStack.translate(-this.getTranslateX() / 16.0F, this.getTranslateY() / 16.0F, this.getTranslateZ() / 16.0F);
      }
   }

   @Internal
   public void apply() {
      this.bone.frameSnapshot = this;
   }

   @Internal
   public void cleanup() {
      this.bone.frameSnapshot = null;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj != null && this.getClass() == obj.getClass() ? this.bone.name().equals(((BoneSnapshot)obj).bone.name()) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.bone.name().hashCode();
   }
}
