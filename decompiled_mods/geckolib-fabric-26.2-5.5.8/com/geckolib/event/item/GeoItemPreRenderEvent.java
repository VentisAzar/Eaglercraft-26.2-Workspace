package com.geckolib.event.item;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class GeoItemPreRenderEvent<T extends net.minecraft.world.item.Item & GeoAnimatable> implements GeoRenderEvent.Item.Pre<T> {
   public static final Event<GeoItemPreRenderEvent.Listener> EVENT = EventFactory.createArrayBacked(
      GeoItemPreRenderEvent.Listener.class, (GeoItemPreRenderEvent.Listener<>)event -> true, listeners -> event -> {
         for (GeoItemPreRenderEvent.Listener<?> listener : listeners) {
            if (!listener.handle(event)) {
               return false;
            }
         }

         return true;
      }
   );
   private final RenderPassInfo<GeoRenderState> renderPassInfo;
   private final SubmitNodeCollector renderTasks;

   public GeoItemPreRenderEvent(RenderPassInfo<GeoRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
      this.renderPassInfo = renderPassInfo;
      this.renderTasks = renderTasks;
   }

   @Override
   public RenderPassInfo<GeoRenderState> getRenderPassInfo() {
      return this.renderPassInfo;
   }

   @Override
   public GeoItemRenderer<T> getRenderer() {
      return (GeoItemRenderer<T>)this.renderPassInfo.renderer();
   }

   @Internal
   @Override
   public GeoRenderState getRenderState() {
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
   public interface Listener<T extends net.minecraft.world.item.Item & GeoAnimatable> {
      boolean handle(GeoItemPreRenderEvent<T> var1);
   }
}
