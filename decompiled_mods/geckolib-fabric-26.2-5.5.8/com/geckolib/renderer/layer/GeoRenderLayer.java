package com.geckolib.renderer.layer;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import java.util.function.BiConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import org.jspecify.annotations.Nullable;

public abstract class GeoRenderLayer<T extends GeoAnimatable, O, R extends GeoRenderState> {
   protected final GeoRenderer<T, O, R> renderer;

   public GeoRenderLayer(GeoRenderer<T, O, R> renderer) {
      this.renderer = renderer;
   }

   public GeoModel<T> getGeoModel() {
      return this.renderer.getGeoModel();
   }

   public BakedGeoModel getDefaultBakedModel(GeoRenderState renderState) {
      return this.getGeoModel().getBakedModel(this.getGeoModel().getModelResource(renderState));
   }

   public GeoRenderer<T, O, R> getRenderer() {
      return this.renderer;
   }

   protected Identifier getTextureResource(R renderState) {
      return this.renderer.getTextureLocation(renderState);
   }

   @OverrideOnly
   public void addRenderData(T animatable, @Nullable O relatedObject, R renderState, float partialTick) {
   }

   public void preRender(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
   }

   public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
   }

   public void addPerBoneRender(RenderPassInfo<R> renderPassInfo, BiConsumer<GeoBone, PerBoneRender<R>> consumer) {
   }
}
