package com.geckolib.event.armor;

import com.geckolib.animatable.GeoItem;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class GeoArmorPreRenderEvent<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> implements GeoRenderEvent.Armor.Pre<T, R> {
   public static final Event<GeoArmorPreRenderEvent.Listener> EVENT = EventFactory.createArrayBacked(
      GeoArmorPreRenderEvent.Listener.class, (GeoArmorPreRenderEvent.Listener<, >)event -> true, listeners -> event -> {
         for (GeoArmorPreRenderEvent.Listener<?, ?> listener : listeners) {
            if (!listener.handle(event)) {
               return false;
            }
         }

         return true;
      }
   );
   private final RenderPassInfo<R> renderPassInfo;
   private final SubmitNodeCollector renderTasks;

   public GeoArmorPreRenderEvent(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
      this.renderPassInfo = renderPassInfo;
      this.renderTasks = renderTasks;
   }

   @Override
   public RenderPassInfo<R> getRenderPassInfo() {
      return this.renderPassInfo;
   }

   @Override
   public GeoArmorRenderer<T, R> getRenderer() {
      return (GeoArmorRenderer<T, R>)this.renderPassInfo.renderer();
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
   public interface Listener<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> {
      boolean handle(GeoArmorPreRenderEvent<T, R> var1);
   }
}
