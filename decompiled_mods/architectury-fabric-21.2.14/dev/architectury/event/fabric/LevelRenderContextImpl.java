package dev.architectury.event.fabric;

import dev.architectury.event.events.client.ClientLevelRenderEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.AbstractLevelRenderContext;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;

@Environment(EnvType.CLIENT)
class LevelRenderContextImpl implements ClientLevelRenderEvent.RenderContext {
   private final AbstractLevelRenderContext context;

   LevelRenderContextImpl(AbstractLevelRenderContext context) {
      this.context = context;
   }

   @Override
   public LevelRenderer levelRenderer() {
      return this.context.levelRenderer();
   }

   @Override
   public LevelRenderState levelRenderState() {
      return this.context.levelState();
   }
}
