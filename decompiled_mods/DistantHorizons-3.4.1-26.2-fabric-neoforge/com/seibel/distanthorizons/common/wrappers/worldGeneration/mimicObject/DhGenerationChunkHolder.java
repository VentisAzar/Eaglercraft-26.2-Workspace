package com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject;

import java.util.concurrent.CompletableFuture;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.world.level.ChunkPos;

public class DhGenerationChunkHolder extends GenerationChunkHolder {
   public DhGenerationChunkHolder(ChunkPos pos) {
      super(pos);
   }

   public int getTicketLevel() {
      return 0;
   }

   public int getQueueLevel() {
      return 0;
   }

   protected void addSaveDependency(CompletableFuture<?> completableFuture) {
   }
}
