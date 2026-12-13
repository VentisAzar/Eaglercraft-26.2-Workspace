package com.ishland.c2me.notickvd.mixin;

import com.ishland.c2me.base.common.theinterface.IFastChunkHolder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkResult;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ChunkHolder.class)
public abstract class MixinChunkHolder {
   @Shadow
   public abstract CompletableFuture<ChunkResult<LevelChunk>> getFullChunkFuture();

   @Redirect(
      method = {"blockChanged", "sectionLightChanged", "getChunkToSend"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;getTickingChunk()Lnet/minecraft/world/level/chunk/LevelChunk;"),
      require = 3
   )
   private LevelChunk redirectWorldChunk(ChunkHolder chunkHolder) {
      return this instanceof IFastChunkHolder fastChunkHolder
         ? fastChunkHolder.c2me$immediateWorldChunk()
         : (LevelChunk)this.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).orElse(null);
   }
}
