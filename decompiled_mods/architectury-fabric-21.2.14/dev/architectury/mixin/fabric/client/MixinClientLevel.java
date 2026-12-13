package dev.architectury.mixin.fabric.client;

import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.common.EntityEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientLevel.ClientLevelData;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class MixinClientLevel {
   @Inject(method = "<init>", at = @At("RETURN"))
   private void construct(
      ClientPacketListener connection,
      ClientLevelData levelData,
      ResourceKey dimension,
      Holder dimensionType,
      int serverChunkRadius,
      int serverSimulationDistance,
      LevelExtractor levelExtractor,
      boolean isDebug,
      long biomeZoomSeed,
      int seaLevel,
      CallbackInfo ci
   ) {
      ClientLifecycleEvent.CLIENT_LEVEL_LOAD.invoker().act((ClientLevel)this);
   }

   @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
   private void addEntity(Entity entity, CallbackInfo ci) {
      if (EntityEvent.ADD.invoker().add(entity, (ClientLevel)this).isFalse()) {
         ci.cancel();
      }
   }
}
