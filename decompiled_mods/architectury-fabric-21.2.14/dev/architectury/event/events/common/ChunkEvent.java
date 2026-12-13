package dev.architectury.event.events.common;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import org.jetbrains.annotations.Nullable;

public interface ChunkEvent {
   Event<ChunkEvent.SaveData> SAVE_DATA = EventFactory.createLoop();
   Event<ChunkEvent.LoadData> LOAD_DATA = EventFactory.createLoop();
   Event<ChunkEvent.Load> LOAD = EventFactory.createLoop();
   Event<ChunkEvent.Unload> UNLOAD = EventFactory.createLoop();

   interface Load {
      void load(LevelChunk var1, Level var2, boolean var3);
   }

   interface LoadData {
      void load(ChunkAccess var1, @Nullable ServerLevel var2, SerializableChunkData var3);
   }

   interface SaveData {
      void save(ChunkAccess var1, ServerLevel var2, SerializableChunkData var3);
   }

   interface Unload {
      void unload(LevelChunk var1, Level var2);
   }
}
