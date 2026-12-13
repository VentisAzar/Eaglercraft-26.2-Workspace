package com.ishland.c2me.rewrites.chunksystem.common.ducks;

import net.minecraft.world.level.ChunkPos;

public interface IPOIUnloading {
   void c2me$unloadPoi(ChunkPos var1);

   default boolean c2me$shouldUnloadPoi(ChunkPos pos) {
      return false;
   }
}
