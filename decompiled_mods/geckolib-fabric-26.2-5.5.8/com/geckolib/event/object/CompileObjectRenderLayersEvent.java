package com.geckolib.event.object;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class CompileObjectRenderLayersEvent<T extends GeoAnimatable, E, R extends GeoRenderState> implements GeoRenderEvent.Object.CompileRenderLayers<T, E, R> {
   public static final Event<CompileObjectRenderLayersEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileObjectRenderLayersEvent.Listener.class, (CompileObjectRenderLayersEvent.Listener<, , >)post -> {}, listeners -> event -> {
         for (CompileObjectRenderLayersEvent.Listener<?, ?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoObjectRenderer<T, E, R> renderer;

   public CompileObjectRenderLayersEvent(GeoObjectRenderer<T, E, R> renderer) {
      this.renderer = renderer;
   }

   @Override
   public GeoObjectRenderer<T, E, R> getRenderer() {
      return this.renderer;
   }

   @FunctionalInterface
   public interface Listener<T extends GeoAnimatable, E, R extends GeoRenderState> {
      void handle(CompileObjectRenderLayersEvent<T, E, R> var1);
   }
}
