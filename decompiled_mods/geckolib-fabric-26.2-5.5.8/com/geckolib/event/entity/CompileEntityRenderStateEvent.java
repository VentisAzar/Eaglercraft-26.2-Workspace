package com.geckolib.event.entity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoEntityRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CompileEntityRenderStateEvent<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState>
   implements GeoRenderEvent.Entity.CompileRenderState<T, R> {
   public static final Event<CompileEntityRenderStateEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileEntityRenderStateEvent.Listener.class, (CompileEntityRenderStateEvent.Listener<, >)post -> {}, listeners -> event -> {
         for (CompileEntityRenderStateEvent.Listener<?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoEntityRenderer<T, R> renderer;
   private final R renderState;
   private final T animatable;

   public CompileEntityRenderStateEvent(GeoEntityRenderer<T, R> renderer, R renderState, T animatable) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.animatable = animatable;
   }

   @Override
   public GeoEntityRenderer<T, R> getRenderer() {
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

   @FunctionalInterface
   public interface Listener<T extends net.minecraft.world.entity.Entity & GeoAnimatable, R extends EntityRenderState> {
      void handle(CompileEntityRenderStateEvent<T, R> var1);
   }
}
