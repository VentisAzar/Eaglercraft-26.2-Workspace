package com.geckolib.renderer.base;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jspecify.annotations.Nullable;

public non-sealed interface GeoRenderer<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRendererInternals<T, O, R> {
   @Override
   default int getRenderColor(T animatable, @Nullable O relatedObject, float partialTick) {
      return -1;
   }

   @Override
   default int getPackedOverlay(T animatable, @Nullable O relatedObject, float u, float partialTick) {
      return OverlayTexture.NO_OVERLAY;
   }

   default float getMotionAnimThreshold(T animatable) {
      return 0.015F;
   }

   default @Nullable RenderType getRenderType(R renderState, Identifier texture) {
      return RenderTypes.entityCutout(texture);
   }

   @OverrideOnly
   @Override
   default void addRenderData(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
   }

   @Override
   default void setMolangQueryValues(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
   }

   default void performRenderPass(R renderState, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState) {
      this.performRenderPass(renderState, poseStack, renderTasks, cameraState, null);
   }

   default void performRenderPass(
      R renderState,
      PoseStack poseStack,
      SubmitNodeCollector renderTasks,
      CameraRenderState cameraState,
      @Nullable List<RenderPassInfo.BoneUpdater<R>> boneUpdaters
   ) {
      poseStack.pushPose();
      RenderType renderType = this.getRenderType(renderState, this.getTextureLocation(renderState));
      RenderPassInfo<R> renderPassInfo = RenderPassInfo.create(this, renderState, poseStack, cameraState, renderType != null);
      if (boneUpdaters != null) {
         for (RenderPassInfo.BoneUpdater<R> boneUpdater : boneUpdaters) {
            renderPassInfo.addBoneUpdater(boneUpdater);
         }
      }

      if (this.firePreRenderEvent(renderPassInfo, renderTasks)) {
         this.preRenderPass(renderPassInfo, renderTasks);
         this.scaleModelForRender(renderPassInfo, 1.0F, 1.0F);
         this.adjustRenderPose(renderPassInfo);
         this.preApplyRenderLayers(renderPassInfo, renderTasks);
         renderPassInfo.captureModelRenderPose();
         this.submitRenderTasks(renderPassInfo, renderTasks, renderType);
         this.submitPerBoneRenderTasks(renderPassInfo, renderTasks);
         this.applyRenderLayers(renderPassInfo, renderTasks);
      }

      poseStack.popPose();
      this.postRenderPass(renderPassInfo, renderTasks);
   }

   default void preRenderPass(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
   }

   default void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
      if (widthScale != 1.0F || heightScale != 1.0F) {
         renderPassInfo.poseStack().scale(widthScale, heightScale, widthScale);
      }
   }

   default void adjustRenderPose(RenderPassInfo<R> renderPassInfo) {
   }

   default void adjustModelBonesForRender(RenderPassInfo<R> renderPassInfo, BoneSnapshots snapshots) {
   }

   default void submitRenderTasks(RenderPassInfo<R> renderPassInfo, OrderedSubmitNodeCollector renderTasks, @Nullable RenderType renderType) {
      if (renderType != null) {
         int packedLight = renderPassInfo.packedLight();
         int packedOverlay = renderPassInfo.packedOverlay();
         int renderColor = renderPassInfo.renderColor();
         BakedGeoModel model = renderPassInfo.model();
         if (model.isMissingno()) {
            this.submitMissingModelRender(renderPassInfo, renderTasks);
         } else {
            renderTasks.submitCustomGeometry(renderPassInfo.poseStack(), renderType, (pose, vertexConsumer) -> {
               PoseStack poseStack = renderPassInfo.poseStack();
               poseStack.pushPose();
               poseStack.last().set(pose);
               renderPassInfo.renderPosed(() -> renderPassInfo.model().render(renderPassInfo, vertexConsumer, packedLight, packedOverlay, renderColor));
               poseStack.popPose();
            });
         }
      }
   }

   default void postRenderPass(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
   }
}
