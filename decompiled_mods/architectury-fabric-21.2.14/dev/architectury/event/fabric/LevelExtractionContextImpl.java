package dev.architectury.event.fabric;

import dev.architectury.event.events.client.ClientLevelRenderEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;

@Environment(EnvType.CLIENT)
final class LevelExtractionContextImpl extends LevelRenderContextImpl implements ClientLevelRenderEvent.ExtractionContext {
   private final LevelExtractionContext context;

   LevelExtractionContextImpl(LevelExtractionContext context) {
      super(context);
      this.context = context;
   }

   @Override
   public ClientLevel level() {
      return this.context.level();
   }

   @Override
   public Camera camera() {
      return this.context.camera();
   }

   @Override
   public DeltaTracker deltaTracker() {
      return this.context.deltaTracker();
   }
}
