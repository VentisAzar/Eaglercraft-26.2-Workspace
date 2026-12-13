package com.geckolib.event.replacedentity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class GeoReplacedEntityPreRenderEvent<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState>
   implements GeoRenderEvent.ReplacedEntity.Pre<T, E, R> {
   public static final Event<GeoReplacedEntityPreRenderEvent.Listener> EVENT = EventFactory.createArrayBacked(
      GeoReplacedEntityPreRenderEvent.Listener.class, (GeoReplacedEntityPreRenderEvent.Listener<, , >)event -> true, listeners -> event -> {
         for (GeoReplacedEntityPreRenderEvent.Listener<?, ?, ?> listener : listeners) {
            if (!listener.handle(event)) {
               return false;
            }
         }

         return true;
      }
   );
   private final RenderPassInfo<R> renderPassInfo;
   private final SubmitNodeCollector renderTasks;

   public GeoReplacedEntityPreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      this.renderPassInfo = renderPassInfo;
      this.renderTasks = renderTasks;
   }

   @Override
   public RenderPassInfo<R> getRenderPassInfo() {
      return this.renderPassInfo;
   }

   @Override
   public GeoReplacedEntityRenderer<T, E, R> getRenderer() {
      return (GeoReplacedEntityRenderer<T, E, R>)this.renderPassInfo.renderer();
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
   public interface Listener<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState> {
      boolean handle(GeoReplacedEntityPreRenderEvent<T, E, R> var1);
   }
}
