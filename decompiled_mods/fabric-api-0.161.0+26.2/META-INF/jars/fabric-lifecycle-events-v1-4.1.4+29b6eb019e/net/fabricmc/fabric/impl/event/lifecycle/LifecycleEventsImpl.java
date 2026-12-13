package net.fabricmc.fabric.impl.event.lifecycle;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

public final class LifecycleEventsImpl implements ModInitializer {
   public void onInitialize() {
      ServerChunkEvents.CHUNK_LOAD.register((ServerChunkEvents.Load)(level, chunk, generated) -> ((LoadedChunksCache)level).fabric_markLoaded(chunk));
      ServerChunkEvents.CHUNK_UNLOAD.register((ServerChunkEvents.Unload)(level, chunk) -> ((LoadedChunksCache)level).fabric_markUnloaded(chunk));
      ServerChunkEvents.CHUNK_UNLOAD.register((ServerChunkEvents.Unload)(level, chunk) -> {
         for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
            ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, level);
         }
      });
      ServerLevelEvents.UNLOAD.register((ServerLevelEvents.Unload)(server, level) -> {
         for (LevelChunk chunk : ((LoadedChunksCache)level).fabric_getLoadedChunks()) {
            for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
               ((ServerBlockEntityEvents.Unload)ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.invoker()).onUnload(blockEntity, level);
            }
         }

         for (Entity entity : level.getAllEntities()) {
            ((ServerEntityEvents.Unload)ServerEntityEvents.ENTITY_UNLOAD.invoker()).onUnload(entity, level);
         }
      });
   }
}
