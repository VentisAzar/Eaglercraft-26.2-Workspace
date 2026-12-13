package com.geckolib.event.item;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CompileItemRenderStateEvent<T extends net.minecraft.world.item.Item & GeoAnimatable> implements GeoRenderEvent.Item.CompileRenderState<T> {
   public static final Event<CompileItemRenderStateEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileItemRenderStateEvent.Listener.class, (CompileItemRenderStateEvent.Listener<>)post -> {}, listeners -> event -> {
         for (CompileItemRenderStateEvent.Listener<?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoItemRenderer<T> renderer;
   private final GeoRenderState renderState;
   private final T animatable;
   private final GeoItemRenderer.RenderData renderData;

   public CompileItemRenderStateEvent(GeoItemRenderer<T> renderer, GeoRenderState renderState, T animatable, GeoItemRenderer.RenderData renderData) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.animatable = animatable;
      this.renderData = renderData;
   }

   @Override
   public GeoItemRenderer<T> getRenderer() {
      return this.renderer;
   }

   @Override
   public T getAnimatable() {
      return this.animatable;
   }

   @Override
   public GeoItemRenderer.RenderData getRenderData() {
      return this.renderData;
   }

   @Internal
   @Override
   public GeoRenderState getRenderState() {
      return this.renderState;
   }

   @FunctionalInterface
   public interface Listener<T extends net.minecraft.world.item.Item & GeoAnimatable> {
      void handle(CompileItemRenderStateEvent<T> var1);
   }
}
