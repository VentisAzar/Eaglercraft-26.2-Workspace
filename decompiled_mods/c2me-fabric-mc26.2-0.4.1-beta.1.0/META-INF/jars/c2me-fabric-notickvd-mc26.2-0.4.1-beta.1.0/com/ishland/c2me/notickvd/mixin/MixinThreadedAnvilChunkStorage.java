package com.ishland.c2me.notickvd.mixin;

import java.util.List;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.PlayerMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkMap.class)
public abstract class MixinThreadedAnvilChunkStorage {
   @Shadow
   @Final
   private BlockableEventLoop<Runnable> mainThreadExecutor;
   @Shadow
   @Final
   private PlayerMap playerMap;

   @Shadow
   public abstract List<ServerPlayer> getPlayers(ChunkPos var1, boolean var2);

   @Shadow
   protected abstract void onChunkReadyToSend(ChunkHolder var1, LevelChunk var2);

   @ModifyArg(method = "setServerViewDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(III)I"), index = 2)
   private int modifyMaxVD(int max) {
      return 65536;
   }

   @Redirect(
      method = "getChunkToSend",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;getChunkToSend()Lnet/minecraft/world/level/chunk/LevelChunk;")
   )
   private LevelChunk redirectSendWatchPacketsGetWorldChunk(ChunkHolder chunkHolder) {
      return (LevelChunk)chunkHolder.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).orElse(null);
   }
}
