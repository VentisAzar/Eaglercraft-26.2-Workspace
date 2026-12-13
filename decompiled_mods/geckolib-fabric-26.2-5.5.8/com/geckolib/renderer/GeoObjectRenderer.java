package com.geckolib.renderer;

import com.geckolib.GeckoLibClientServices;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.DataTickets;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.renderer.layer.GeoRenderLayersContainer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jspecify.annotations.Nullable;

public class GeoObjectRenderer<T extends GeoAnimatable, O, R extends GeoRenderState> implements GeoRenderer<T, O, R> {
   protected final GeoRenderLayersContainer<T, O, R> renderLayers = new GeoRenderLayersContainer<>(this);
   protected final GeoModel<T> model;
   protected float scaleWidth = 1.0F;
   protected float scaleHeight = 1.0F;

   public GeoObjectRenderer(GeoModel<T> model) {
      this.model = model;
   }

   @Override
   public void scaleModelForRender(RenderPassInfo<R> renderPassInfo, float widthScale, float heightScale) {
      GeoRenderer.super.scaleModelForRender(renderPassInfo, this.scaleWidth * widthScale, this.scaleHeight * heightScale);
   }

   @Override
   public void adjustRenderPose(RenderPassInfo<R> renderPassInfo) {
      renderPassInfo.poseStack().translate(0.5F, 0.51F, 0.5F);
   }

   public void performRenderPass(
      T animatable, O relatedObject, PoseStack poseStack, SubmitNodeCollector renderTasks, CameraRenderState cameraState, int packedLight, float partialTick
   ) {
      this.performRenderPass(animatable, relatedObject, poseStack, renderTasks, cameraState, packedLight, partialTick, null);
   }

   public void performRenderPass(
      T animatable,
      O relatedObject,
      PoseStack poseStack,
      SubmitNodeCollector renderTasks,
      CameraRenderState cameraState,
      int packedLight,
      float partialTick,
      RenderPassInfo.@Nullable BoneUpdater<R> boneUpdater
   ) {
      R renderState = this.fillRenderState(animatable, relatedObject, this.createRenderState(animatable, null), partialTick);
      renderState.addGeckolibData(DataTickets.PACKED_LIGHT, packedLight);
      GeoRenderer.super.performRenderPass(renderState, poseStack, renderTasks, cameraState, boneUpdater == null ? null : List.of(boneUpdater));
   }

   @Override
   public R createRenderState(T animatable, @Nullable O relatedObject) {
      return (R)(new GeoRenderState.Impl());
   }

   @Override
   public GeoModel<T> getGeoModel() {
      return this.model;
   }

   @Override
   public List<GeoRenderLayer<T, O, R>> getRenderLayers() {
      return this.renderLayers.getRenderLayers();
   }

   public GeoObjectRenderer<T, O, R> withRenderLayer(Function<? super GeoObjectRenderer<T, O, R>, GeoRenderLayer<T, O, R>> renderLayer) {
      return this.withRenderLayer(renderLayer.apply(this));
   }

   public GeoObjectRenderer<T, O, R> withRenderLayer(GeoRenderLayer<T, O, R> renderLayer) {
      this.renderLayers.addLayer(renderLayer);
      return this;
   }

   public GeoObjectRenderer<T, O, R> withScale(float scale) {
      return this.withScale(scale, scale);
   }

   public GeoObjectRenderer<T, O, R> withScale(float scaleWidth, float scaleHeight) {
      this.scaleWidth = scaleWidth;
      this.scaleHeight = scaleHeight;
      return this;
   }

   @Override
   public void fireCompileRenderLayersEvent() {
      GeckoLibClientServices.EVENTS.fireCompileObjectRenderLayers(this);
   }

   @Override
   public void fireCompileRenderStateEvent(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
      GeckoLibClientServices.EVENTS.fireCompileObjectRenderState(this, renderState, animatable, relatedObject);
   }

   @Override
   public boolean firePreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      return GeckoLibClientServices.EVENTS.fireObjectPreRender(renderPassInfo, renderTasks);
   }
}
