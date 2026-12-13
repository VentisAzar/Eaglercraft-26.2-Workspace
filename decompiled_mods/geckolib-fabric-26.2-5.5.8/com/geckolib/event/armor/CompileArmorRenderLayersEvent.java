package com.geckolib.event.armor;

import com.geckolib.animatable.GeoItem;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoArmorRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class CompileArmorRenderLayersEvent<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState>
   implements GeoRenderEvent.Armor.CompileRenderLayers<T, R> {
   public static final Event<CompileArmorRenderLayersEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileArmorRenderLayersEvent.Listener.class, (CompileArmorRenderLayersEvent.Listener<, >)post -> {}, listeners -> event -> {
         for (CompileArmorRenderLayersEvent.Listener<?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoArmorRenderer<T, R> renderer;

   public CompileArmorRenderLayersEvent(GeoArmorRenderer<T, R> renderer) {
      this.renderer = renderer;
   }

   @Override
   public GeoArmorRenderer<T, R> getRenderer() {
      return this.renderer;
   }

   @FunctionalInterface
   public interface Listener<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> {
      void handle(CompileArmorRenderLayersEvent<T, R> var1);
   }
}
