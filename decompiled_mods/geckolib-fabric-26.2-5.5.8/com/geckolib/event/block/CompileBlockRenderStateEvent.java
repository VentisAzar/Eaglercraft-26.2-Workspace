package com.geckolib.event.block;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoBlockRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CompileBlockRenderStateEvent<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState>
   implements GeoRenderEvent.Block.CompileRenderState<T, R> {
   public static final Event<CompileBlockRenderStateEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileBlockRenderStateEvent.Listener.class, (CompileBlockRenderStateEvent.Listener<, >)post -> {}, listeners -> event -> {
         for (CompileBlockRenderStateEvent.Listener<?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoBlockRenderer<T, R> renderer;
   private final R renderState;
   private final T animatable;

   public CompileBlockRenderStateEvent(GeoBlockRenderer<T, R> renderer, R renderState, T animatable) {
      this.renderer = renderer;
      this.renderState = renderState;
      this.animatable = animatable;
   }

   @Override
   public GeoBlockRenderer<T, R> getRenderer() {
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
   public interface Listener<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> {
      void handle(CompileBlockRenderStateEvent<T, R> var1);
   }
}
