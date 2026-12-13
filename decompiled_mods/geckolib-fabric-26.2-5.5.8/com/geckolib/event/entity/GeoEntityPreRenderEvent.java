package com.geckolib.event.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class GeoEntityPreRenderEvent<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState>
   implements GeoRenderEvent.Entity.Pre<T, R> {
   public static final Event<GeoEntityPreRenderEvent.Listener> EVENT = EventFactory.createArrayBacked(
      GeoEntityPreRenderEvent.Listener.class, (GeoEntityPreRenderEvent.Listener<, >)event -> true, listeners -> event -> {
         for (GeoEntityPreRenderEvent.Listener<?, ?> listener : listeners) {
            if (!listener.handle(event)) {
               return false;
            }
         }

         return true;
      }
   );
   private final RenderPassInfo<R> renderPassInfo;
   private final SubmitNodeCollector renderTasks;

   public GeoEntityPreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      this.renderPassInfo = renderPassInfo;
      this.renderTasks = renderTasks;
   }

   @Override
   public RenderPassInfo<R> getRenderPassInfo() {
      return this.renderPassInfo;
   }

   @Override
   public GeoEntityRenderer<T, R> getRenderer() {
      return (GeoEntityRenderer<T, R>)this.renderPassInfo.renderer();
   }

   @Internal
   public R getRenderState() {
      return (R)this.renderPassInfo.renderState();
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
   public interface Listener<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState> {
      boolean handle(GeoEntityPreRenderEvent<T, R> var1);
   }
}
