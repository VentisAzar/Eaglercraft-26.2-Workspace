package com.ishland.c2me.rewrites.chunksystem.common.fapi;

import com.ishland.c2me.base.mixin.access.fapi.IArrayBackedEvent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.FullChunkStatusChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.Generate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents.Unload;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LifecycleEventInvoker {
   private static final Logger LOGGER = LoggerFactory.getLogger(LifecycleEventInvoker.class);
   private static boolean cachedNeedsInvokeChunkLevelTypeChange = false;

   public static void invokeChunkLoaded(ServerLevel world, LevelChunk chunk, boolean newChunk) {
      try {
         ((Load)ServerChunkEvents.CHUNK_LOAD.invoker()).onChunkLoad(world, chunk, newChunk);
         if (newChunk) {
            ((Generate)ServerChunkEvents.CHUNK_GENERATE.invoker()).onChunkGenerate(world, chunk);
         }
      } catch (Throwable t) {
         LOGGER.error("Failed to invoke chunk load event (world={}, pos={}, newChunk={})", new Object[]{world, chunk.getPos(), newChunk, t});
      }
   }

   public static void invokeChunkUnload(ServerLevel world, LevelChunk chunk) {
      try {
         ((Unload)ServerChunkEvents.CHUNK_UNLOAD.invoker()).onChunkUnload(world, chunk);
      } catch (Throwable t) {
         LOGGER.error("Failed to invoke chunk unload event (world={}, pos={})", new Object[]{world, chunk.getPos(), t});
      }
   }

   public static boolean needsInvokeChunkLevelTypeChange() {
      if (cachedNeedsInvokeChunkLevelTypeChange) {
         return true;
      }

      try {
         if (ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE instanceof IArrayBackedEvent<?> accessor0) {
            IArrayBackedEvent<FullChunkStatusChange> accessor = (IArrayBackedEvent<FullChunkStatusChange>)accessor0;
            if (((FullChunkStatusChange[])accessor.c2me$getHandlers()).length > 0) {
               cachedNeedsInvokeChunkLevelTypeChange = true;
               return true;
            } else {
               return false;
            }
         } else {
            LOGGER.warn(
               "Unexpected Event implementation of ServerChunkEvents.CHUNK_LEVEL_TYPE_CHANGE: {}",
               ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE.getClass().getName()
            );
            cachedNeedsInvokeChunkLevelTypeChange = true;
            return true;
         }
      } catch (Throwable t) {
         LOGGER.error("Failed to check if chunk level type change event is needed", t);
         cachedNeedsInvokeChunkLevelTypeChange = true;
         return true;
      }
   }

   public static void invokeChunkLevelTypeChange(ServerLevel world, LevelChunk chunk, FullChunkStatus oldLevelType, FullChunkStatus newLevelType) {
      try {
         ((FullChunkStatusChange)ServerChunkEvents.FULL_CHUNK_STATUS_CHANGE.invoker()).onFullChunkStatusChange(world, chunk, oldLevelType, newLevelType);
      } catch (Throwable t) {
         LOGGER.error(
            "Failed to invoke chunk level type change event (world={}, pos={}, oldLevelType={}, newLevelType={})",
            new Object[]{world, chunk.getPos(), oldLevelType, newLevelType, t}
         );
      }
   }
}
