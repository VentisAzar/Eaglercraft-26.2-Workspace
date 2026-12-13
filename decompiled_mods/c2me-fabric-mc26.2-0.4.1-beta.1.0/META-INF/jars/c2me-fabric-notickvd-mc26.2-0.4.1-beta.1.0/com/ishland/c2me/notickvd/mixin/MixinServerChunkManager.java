package com.ishland.c2me.notickvd.mixin;

import com.ishland.c2me.base.common.theinterface.IFastChunkHolder;
import com.ishland.c2me.base.common.util.FilteringIterable;
import com.ishland.c2me.base.mixin.access.IChunkLevelManager;
import com.ishland.c2me.base.mixin.access.ISimulationDistanceLevelPropagator;
import com.ishland.c2me.base.mixin.access.IThreadedAnvilChunkStorage;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerChunkCache.class)
public class MixinServerChunkManager {
   @Shadow
   @Final
   public ChunkMap chunkMap;

   @WrapOperation(
      method = "tickChunks(Lnet/minecraft/util/profiling/ProfilerFiller;J)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getAllEntities()Ljava/lang/Iterable;")
   )
   private Iterable<Entity> redirectIterateEntities(ServerLevel serverWorld, Operation<Iterable<Entity>> op) {
      Long2ByteMap trackedChunks = ((ISimulationDistanceLevelPropagator)((IChunkLevelManager)((IThreadedAnvilChunkStorage)this.chunkMap).getLevelManager())
            .getSimulationDistanceLevelPropagator())
         .getLevels();
      return new FilteringIterable((Iterable)op.call(new Object[]{serverWorld}), entity -> trackedChunks.containsKey(entity.chunkPosition().pack()));
   }

   @Redirect(
      method = "broadcastChangedChunks",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;getTickingChunk()Lnet/minecraft/world/level/chunk/LevelChunk;")
   )
   private LevelChunk broadcastBorderChunks(ChunkHolder instance) {
      return instance instanceof IFastChunkHolder fastChunkHolder
         ? fastChunkHolder.c2me$immediateWorldChunk()
         : (LevelChunk)instance.getFullChunkFuture().getNow(ChunkHolder.UNLOADED_LEVEL_CHUNK).orElse(null);
   }
}
