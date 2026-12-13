package dev.architectury.event.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.architectury.event.events.client.ClientLevelRenderEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.renderer.SubmitNodeCollector;

@Environment(EnvType.CLIENT)
final class LevelSubmitContextImpl extends LevelRenderContextImpl implements ClientLevelRenderEvent.SubmitContext {
   private final LevelRenderContext context;

   LevelSubmitContextImpl(LevelRenderContext context) {
      super(context);
      this.context = context;
   }

   @Override
   public PoseStack poseStack() {
      return this.context.poseStack();
   }

   @Override
   public SubmitNodeCollector submitNodeCollector() {
      return this.context.submitNodeCollector();
   }
}
