package com.geckolib.event.block;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.event.GeoRenderEvent;
import com.geckolib.renderer.GeoBlockRenderer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;

public class CompileBlockRenderLayersEvent<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState>
   implements GeoRenderEvent.Block.CompileRenderLayers<T, R> {
   public static final Event<CompileBlockRenderLayersEvent.Listener> EVENT = EventFactory.createArrayBacked(
      CompileBlockRenderLayersEvent.Listener.class, (CompileBlockRenderLayersEvent.Listener<, >)post -> {}, listeners -> event -> {
         for (CompileBlockRenderLayersEvent.Listener<?, ?> listener : listeners) {
            listener.handle(event);
         }
      }
   );
   private final GeoBlockRenderer<T, R> renderer;

   public CompileBlockRenderLayersEvent(GeoBlockRenderer<T, R> renderer) {
      this.renderer = renderer;
   }

   @Override
   public GeoBlockRenderer<T, R> getRenderer() {
      return this.renderer;
   }

   @FunctionalInterface
   public interface Listener<T extends BlockEntity & GeoAnimatable, R extends BlockEntityRenderState> {
      void handle(CompileBlockRenderLayersEvent<T, R> var1);
   }
}
