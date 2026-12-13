package com.geckolib.event.object;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class GeoObjectPreRenderEvent<T extends GeoAnimatable, E, R extends GeoRenderState> implements GeoRenderEvent.Object.Pre<T, E, R> {
   public static final Event<GeoObjectPreRenderEvent.Listener> EVENT = EventFactory.createArrayBacked(
      GeoObjectPreRenderEvent.Listener.class, (GeoObjectPreRenderEvent.Listener<, , >)event -> true, listeners -> event -> {
         for (GeoObjectPreRenderEvent.Listener<?, ?, ?> listener : listeners) {
            if (!listener.handle(event)) {
               return false;
            }
         }

         return true;
      }
   );
   private final RenderPassInfo<R> renderPassInfo;
   private final SubmitNodeCollector renderTasks;

   public GeoObjectPreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      this.renderPassInfo = renderPassInfo;
      this.renderTasks = renderTasks;
   }

   @Override
   public RenderPassInfo<R> getRenderPassInfo() {
      return this.renderPassInfo;
   }

   @Override
   public GeoObjectRenderer<T, E, R> getRenderer() {
      return (GeoObjectRenderer<T, E, R>)this.renderPassInfo.renderer();
   }

   @Internal
   @Override
   public R getRenderState() {
      return this.renderPassInfo.renderState();
   }

   @Override
   public PoseStack getPoseStack() {
      return this.renderPassInfo.poseStack();
   }

   @Override
   public BakedGeoModel getModel() {
      return this.renderPassInfo.model();
   }

   @Override
   public SubmitNodeCollector getRenderTasks() {
      return this.renderTasks;
   }

   @Override
   public CameraRenderState getCameraState() {
      return this.renderPassInfo.cameraState();
   }

   @FunctionalInterface
   public interface Listener<T extends GeoAnimatable, E, R extends GeoRenderState> {
      boolean handle(GeoObjectPreRenderEvent<T, E, R> var1);
   }
}
