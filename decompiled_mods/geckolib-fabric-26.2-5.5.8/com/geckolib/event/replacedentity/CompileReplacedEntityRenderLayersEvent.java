package com.geckolib.event.replacedentity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class CompileReplacedEntityRenderLayersEvent<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState>
   implements GeoRenderEvent.ReplacedEntity.CompileRenderLayers<T, E, R> {
   public static final Event<CompileReplacedEntityRenderLayersEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileReplacedEntityRenderLayersEvent.Listener.class, (CompileReplacedEntityRenderLayersEvent.Listener<, , >)post -> {}, listeners -> event -> {
         for (CompileReplacedEntityRenderLayersEvent.Listener<?, ?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoReplacedEntityRenderer<T, E, R> renderer;

   public CompileReplacedEntityRenderLayersEvent(GeoReplacedEntityRenderer<T, E, R> renderer) {
      this.renderer = renderer;
   }

   @Override
   public GeoReplacedEntityRenderer<T, E, R> getRenderer() {
      return this.renderer;
   }

   @FunctionalInterface
   public interface Listener<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState> {
      void handle(CompileReplacedEntityRenderLayersEvent<T, E, R> var1);
   }
}
