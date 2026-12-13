package com.mr_toad.lib.event.custom;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.NotNull;

public class ChunkTickEvents {
   public static final Event<ChunkTickEvents.@NotNull ChunkTick> CHUNK_TICK = EventFactory.createArrayBacked(
      ChunkTickEvents.ChunkTick.class, callbacks -> (chunk, serverWorld, randomTickSpeed) -> {
         for (ChunkTickEvents.ChunkTick callback : callbacks) {
            callback.onChunkTick(chunk, serverWorld, randomTickSpeed);
         }
      }
   );

   @FunctionalInterface
   public interface ChunkTick {
      void onChunkTick(LevelChunk var1, ServerLevel var2, int var3);
   }
}
