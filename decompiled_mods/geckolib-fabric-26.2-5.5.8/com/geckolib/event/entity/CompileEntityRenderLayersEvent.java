package com.geckolib.event.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class CompileEntityRenderLayersEvent<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState>
   implements GeoRenderEvent.Entity.CompileRenderLayers<T, R> {
   public static final Event<CompileEntityRenderLayersEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileEntityRenderLayersEvent.Listener.class, (CompileEntityRenderLayersEvent.Listener<, >)post -> {}, listeners -> event -> {
         for (CompileEntityRenderLayersEvent.Listener<?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoEntityRenderer<T, R> renderer;

   public CompileEntityRenderLayersEvent(GeoEntityRenderer<T, R> renderer) {
      this.renderer = renderer;
   }

   @Override
   public GeoEntityRenderer<T, R> getRenderer() {
      return this.renderer;
   }

   @FunctionalInterface
   public interface Listener<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState> {
      void handle(CompileEntityRenderLayersEvent<T, R> var1);
   }
}
