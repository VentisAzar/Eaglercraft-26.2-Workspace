package net.fabricmc.fabric.impl.event.lifecycle;

import java.util.Set;
import net.minecraft.world.level.chunk.LevelChunk;

public interface LoadedChunksCache {
   Set<LevelChunk> fabric_getLoadedChunks();

   void fabric_markLoaded(LevelChunk var1);

   void fabric_markUnloaded(LevelChunk var1);
}
