package com.geckolib.event.object;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public class CompileObjectRenderStateEvent<T extends GeoAnimatable, E, R extends GeoRenderState> implements GeoRenderEvent.Object.CompileRenderState<T, E, R> {
   public static final Event<CompileObjectRenderStateEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileObjectRenderStateEvent.Listener.class, (CompileObjectRenderStateEvent.Listener<, , >)post -> {}, listeners -> event -> {
         for (CompileObjectRenderStateEvent.Listener<?, ?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoObjectRenderer<T, E, R> renderer;
   private final R renderState;
   private final T animatable;
   private final @Nullable E relatedObject;

   public CompileObjectRenderStateEvent(GeoObjectRenderer<T, E, R> renderer, R renderState, T animatable, @Nullable E relatedObject) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.animatable = animatable;
      this.relatedObject = relatedObject;
   }

   @Override
   public GeoObjectRenderer<T, E, R> getRenderer() {
      return this.renderer;
   }

   @Override
   public T getAnimatable() {
      return this.animatable;
   }

   @Internal
   @Override
   public R getRenderState() {
      return this.renderState;
   }

   @Override
   public @Nullable E getRelatedObject() {
      return this.relatedObject;
   }

   @FunctionalInterface
   public interface Listener<T extends GeoAnimatable, E, R extends GeoRenderState> {
      void handle(CompileObjectRenderStateEvent<T, E, R> var1);
   }
}
