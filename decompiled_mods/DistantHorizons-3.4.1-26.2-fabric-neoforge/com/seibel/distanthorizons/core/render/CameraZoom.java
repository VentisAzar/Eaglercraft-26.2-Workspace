package com.seibel.distanthorizons.core.render;

import com.seibel.distanthorizons.api.enums.config.EDhApiDepthRange;
import com.seibel.distanthorizons.api.objects.math.DhApiMat4f;
import com.seibel.distanthorizons.core.api.internal.rendering.DhRenderState;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.util.math.DhMat4f;
import com.seibel.distanthorizons.core.util.math.DhVec3f;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.IClientLevelWrapper;
import com.seibel.distanthorizons.coreapi.util.MathUtil;

public class CameraZoom {
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   public static final double NOT_ZOOMED_MAGNIFICATION = 1.0;
   private static final double MIN_ZOOM_MAGNIFICATION = 1.5;
   private static final double ZOOM_CONE_PADDING_MULTIPLIER = 1.5;
   public static final CameraZoom INSTANCE = createNotZoomed();
   private static final CameraZoom NOT_ZOOMED = createNotZoomed();
   public double magnification;
   public double coneTanHalfAngle;
   public double lookDirectionX;
   public double lookDirectionZ;
   public double maxViewDistanceInBlocks;
   public double crosshairTargetBlockPosX;
   public double crosshairTargetBlockPosZ;
   public boolean hasCrosshairTarget = false;

   private static CameraZoom createNotZoomed() {
      return new CameraZoom(1.0, 0.0, 0.0, 0.0, 0.0);
   }

   public CameraZoom copy() {
      CameraZoom copy = createNotZoomed();
      copy.set(this);
      return copy;
   }

   private CameraZoom(double magnification, double coneTanHalfAngle, double lookDirectionX, double lookDirectionZ, double maxViewDistanceInBlocks) {
      this.magnification = magnification;
      this.coneTanHalfAngle = coneTanHalfAngle;
      this.lookDirectionX = lookDirectionX;
      this.lookDirectionZ = lookDirectionZ;
      this.maxViewDistanceInBlocks = maxViewDistanceInBlocks;
   }

   public void update(DhRenderState renderState) {
      if (!Config.Client.Advanced.Graphics.Quality.increaseQualityWhenZoomedIn.get()) {
         this.set(NOT_ZOOMED);
      } else {
         DhApiMat4f projectionMatrix = renderState.mcProjectionMatrix;
         if (projectionMatrix == null) {
            this.set(NOT_ZOOMED);
         } else {
            if (projectionMatrix.equals(DhMat4f.IDENTITY)) {
               projectionMatrix = renderState.mcModelViewMatrix;
               if (projectionMatrix == null) {
                  this.set(NOT_ZOOMED);
                  return;
               }
            }

            double projectionYScale = Math.sqrt(MathUtil.pow2(projectionMatrix.m10) + MathUtil.pow2(projectionMatrix.m11) + MathUtil.pow2(projectionMatrix.m12));
            double fovSettingYScale = 1.0 / Math.tan(Math.toRadians(MC_RENDER.getFovSetting()) / 2.0);
            double magnification = projectionYScale / fovSettingYScale;
            if (magnification < 1.5) {
               this.set(NOT_ZOOMED);
            } else {
               double quadraticBase = Config.Client.Advanced.Graphics.Quality.horizontalQuality.get().quadraticBase;
               double maxMagnification = Math.pow(quadraticBase, Config.Client.Advanced.Graphics.Quality.maxZoomQualityIncrease.get().intValue());
               magnification = Math.min(magnification, maxMagnification);
               DhVec3f lookAtVector = MC_RENDER.getLookAtVector();
               double lookLengthXZ = Math.sqrt(MathUtil.pow2(lookAtVector.x) + MathUtil.pow2(lookAtVector.z));
               if (lookLengthXZ < 0.1) {
                  this.set(NOT_ZOOMED);
               } else {
                  double projectionXScale = Math.sqrt(
                     MathUtil.pow2(projectionMatrix.m00) + MathUtil.pow2(projectionMatrix.m01) + MathUtil.pow2(projectionMatrix.m02)
                  );
                  double coneTanHalfAngle = 1.0 / projectionXScale * 1.5;
                  IClientLevelWrapper clientLevelWrapper = renderState.clientLevelWrapper;
                  if (clientLevelWrapper == null) {
                     this.set(NOT_ZOOMED);
                  } else {
                     int levelMinY = clientLevelWrapper.getMinHeight();
                     int levelMaxY = levelMinY + clientLevelWrapper.getMaxHeight();
                     double cameraY = MC_RENDER.getCameraExactPosition().y;
                     double lookPitchInRadians = Math.atan2(lookAtVector.y, lookLengthXZ);
                     double halfVerticalFovInRadians = Math.atan(1.0 / projectionYScale);
                     double topEdgePitchInRadians = lookPitchInRadians + halfVerticalFovInRadians;
                     double bottomEdgePitchInRadians = lookPitchInRadians - halfVerticalFovInRadians;
                     double maxViewDistanceInBlocks = Double.MAX_VALUE;
                     if (topEdgePitchInRadians < 0.0) {
                        maxViewDistanceInBlocks = (cameraY - levelMinY) / Math.tan(-topEdgePitchInRadians);
                     } else if (bottomEdgePitchInRadians > 0.0) {
                        maxViewDistanceInBlocks = (levelMaxY - cameraY) / Math.tan(bottomEdgePitchInRadians);
                     }

                     this.set(magnification, coneTanHalfAngle, lookAtVector.x / lookLengthXZ, lookAtVector.z / lookLengthXZ, maxViewDistanceInBlocks);
                  }
               }
            }
         }
      }
   }

   private void set(CameraZoom that) {
      this.set(that.magnification, that.coneTanHalfAngle, that.lookDirectionX, that.lookDirectionZ, that.maxViewDistanceInBlocks);
      this.crosshairTargetBlockPosX = that.crosshairTargetBlockPosX;
      this.crosshairTargetBlockPosZ = that.crosshairTargetBlockPosZ;
      this.hasCrosshairTarget = that.hasCrosshairTarget;
   }

   private void set(double magnification, double coneTanHalfAngle, double lookDirectionX, double lookDirectionZ, double maxViewDistanceInBlocks) {
      this.magnification = magnification;
      this.coneTanHalfAngle = coneTanHalfAngle;
      this.lookDirectionX = lookDirectionX;
      this.lookDirectionZ = lookDirectionZ;
      this.maxViewDistanceInBlocks = maxViewDistanceInBlocks;
   }

   public void setCrosshairTarget(float centerDepth, RenderParam renderParams) {
      if (centerDepth == renderParams.renderDefinition.getDepthDirection().farDepth) {
         this.hasCrosshairTarget = false;
      } else {
         float ndcZ = renderParams.renderDefinition.getDepthRange() == EDhApiDepthRange.ZERO_TO_POS_ONE ? centerDepth : centerDepth * 2.0F - 1.0F;
         DhApiMat4f inverseMvmProjectionMatrix = renderParams.dhInverseMvmProjectionMatrix;
         float cameraOffsetX = inverseMvmProjectionMatrix.m02 * ndcZ + inverseMvmProjectionMatrix.m03;
         float cameraOffsetZ = inverseMvmProjectionMatrix.m22 * ndcZ + inverseMvmProjectionMatrix.m23;
         float cameraOffsetW = inverseMvmProjectionMatrix.m32 * ndcZ + inverseMvmProjectionMatrix.m33;
         this.crosshairTargetBlockPosX = renderParams.exactCameraPosition.x + cameraOffsetX / cameraOffsetW;
         this.crosshairTargetBlockPosZ = renderParams.exactCameraPosition.z + cameraOffsetZ / cameraOffsetW;
         this.hasCrosshairTarget = true;
      }
   }

   public boolean coneIntersectsCircle(double coneOriginX, double coneOriginZ, double circleCenterX, double circleCenterZ, double circleRadius) {
      double offsetX = circleCenterX - coneOriginX;
      double offsetZ = circleCenterZ - coneOriginZ;
      double distanceAlongLook = offsetX * this.lookDirectionX + offsetZ * this.lookDirectionZ;
      if (distanceAlongLook < -circleRadius) {
         return false;
      }

      if (distanceAlongLook - circleRadius > this.maxViewDistanceInBlocks) {
         return false;
      }

      double distanceAcrossLook = Math.abs(offsetX * this.lookDirectionZ - offsetZ * this.lookDirectionX);
      return distanceAcrossLook <= distanceAlongLook * this.coneTanHalfAngle + circleRadius;
   }

   public double getAngleFromLookDirection(double originX, double originZ, double circleCenterX, double circleCenterZ, double circleRadius) {
      double offsetX = circleCenterX - originX;
      double offsetZ = circleCenterZ - originZ;
      double distanceAlongLook = offsetX * this.lookDirectionX + offsetZ * this.lookDirectionZ;
      double distanceAcrossLook = Math.max(0.0, Math.abs(offsetX * this.lookDirectionZ - offsetZ * this.lookDirectionX) - circleRadius);
      return Math.atan2(distanceAcrossLook, distanceAlongLook);
   }
}
