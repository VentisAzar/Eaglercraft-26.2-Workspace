package com.geckolib.event.replacedentity;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoReplacedEntityRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CompileReplacedEntityRenderStateEvent<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState>
   implements GeoRenderEvent.ReplacedEntity.CompileRenderState<T, E, R> {
   public static final Event<CompileReplacedEntityRenderStateEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileReplacedEntityRenderStateEvent.Listener.class, (CompileReplacedEntityRenderStateEvent.Listener<, , >)post -> {}, listeners -> event -> {
         for (CompileReplacedEntityRenderStateEvent.Listener<?, ?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoReplacedEntityRenderer<T, E, R> renderer;
   private final R renderState;
   private final T animatable;
   private final E entity;

   public CompileReplacedEntityRenderStateEvent(GeoReplacedEntityRenderer<T, E, R> renderer, R renderState, T animatable, E entity) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.animatable = animatable;
      this.entity = entity;
   }

   @Override
   public GeoReplacedEntityRenderer<T, E, R> getRenderer() {
      return this.renderer;
   }

   @Override
   public net.minecraft.world.entity.Entity getReplacedEntity() {
      return this.entity;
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
   public interface Listener<T extends GeoAnimatable, E extends net.minecraft.world.entity.Entity, R extends EntityRenderState> {
      void handle(CompileReplacedEntityRenderStateEvent<T, E, R> var1);
   }
}
