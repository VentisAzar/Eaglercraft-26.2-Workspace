package com.geckolib.event.item;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoItemRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class CompileItemRenderLayersEvent<T extends net.minecraft.world.item.Item & GeoAnimatable> implements GeoRenderEvent.Item.CompileRenderLayers<T> {
   public static final Event<CompileItemRenderLayersEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileItemRenderLayersEvent.Listener.class, (CompileItemRenderLayersEvent.Listener<>)post -> {}, listeners -> event -> {
         for (CompileItemRenderLayersEvent.Listener<?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoItemRenderer<T> renderer;

   public CompileItemRenderLayersEvent(GeoItemRenderer<T> renderer) {
      this.renderer = renderer;
   }

   @Override
   public GeoItemRenderer<T> getRenderer() {
      return this.renderer;
   }

   @FunctionalInterface
   public interface Listener<T extends net.minecraft.world.item.Item & GeoAnimatable> {
      void handle(CompileItemRenderLayersEvent<T> var1);
   }
}
