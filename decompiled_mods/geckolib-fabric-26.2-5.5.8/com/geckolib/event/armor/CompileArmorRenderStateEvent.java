package com.geckolib.event.armor;

import com.geckolib.animatable.GeoItem;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoArmorRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CompileArmorRenderStateEvent<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState>
   implements GeoRenderEvent.Armor.CompileRenderState<T, R> {
   public static final Event<CompileArmorRenderStateEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileArmorRenderStateEvent.Listener.class, (CompileArmorRenderStateEvent.Listener<, >)post -> {}, listeners -> event -> {
         for (CompileArmorRenderStateEvent.Listener<?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoArmorRenderer<T, R> renderer;
   private final R renderState;
   private final T animatable;
   private final GeoArmorRenderer.RenderData renderData;

   public CompileArmorRenderStateEvent(GeoArmorRenderer<T, R> renderer, R renderState, T animatable, GeoArmorRenderer.RenderData renderData) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.animatable = animatable;
      this.renderData = renderData;
   }

   @Override
   public GeoArmorRenderer<T, R> getRenderer() {
      return this.renderer;
   }

   @Override
   public T getAnimatable() {
      return this.animatable;
   }

   @Internal
   public R getRenderState() {
      return this.renderState;
   }

   @Override
   public GeoArmorRenderer.RenderData getRenderData() {
      return this.renderData;
   }

   @FunctionalInterface
   public interface Listener<T extends net.minecraft.world.item.Item & GeoItem, R extends HumanoidRenderState> {
      void handle(CompileArmorRenderStateEvent<T, R> var1);
   }
}
