package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ServerChunkEvents {
   public static final Event<ServerChunkEvents.Load> CHUNK_LOAD = EventFactory.createArrayBacked(
      ServerChunkEvents.Load.class, callbacks -> (serverLevel, chunk, generated) -> {
         for (ServerChunkEvents.Load callback : callbacks) {
            callback.onChunkLoad(serverLevel, chunk, generated);
         }
      }
   );
   @Deprecated
   public static final Event<ServerChunkEvents.Generate> CHUNK_GENERATE = EventFactory.createArrayBacked(
      ServerChunkEvents.Generate.class, callbacks -> (serverLevel, chunk) -> {
         for (ServerChunkEvents.Generate callback : callbacks) {
            callback.onChunkGenerate(serverLevel, chunk);
         }
      }
   );
   public static final Event<ServerChunkEvents.Unload> CHUNK_UNLOAD = EventFactory.createArrayBacked(
      ServerChunkEvents.Unload.class, callbacks -> (serverLevel, chunk) -> {
         for (ServerChunkEvents.Unload callback : callbacks) {
            callback.onChunkUnload(serverLevel, chunk);
         }
      }
   );
   public static final Event<ServerChunkEvents.FullChunkStatusChange> FULL_CHUNK_STATUS_CHANGE = EventFactory.createArrayBacked(
      ServerChunkEvents.FullChunkStatusChange.class,
      (ServerChunkEvents.FullChunkStatusChange)(level, chunk, oldChunkStatus, newChunkStatus) -> {},
      callbacks -> (serverLevel, chunk, oldChunkStatus, newChunkStatus) -> {
         for (ServerChunkEvents.FullChunkStatusChange callback : callbacks) {
            callback.onFullChunkStatusChange(serverLevel, chunk, oldChunkStatus, newChunkStatus);
         }
      }
   );

   private ServerChunkEvents() {
   }

   @FunctionalInterface
   public interface FullChunkStatusChange {
      void onFullChunkStatusChange(ServerLevel var1, LevelChunk var2, FullChunkStatus var3, FullChunkStatus var4);
   }

   @FunctionalInterface
   public interface Generate {
      void onChunkGenerate(ServerLevel var1, LevelChunk var2);
   }

   @FunctionalInterface
   public interface Load {
      void onChunkLoad(ServerLevel var1, LevelChunk var2, boolean var3);
   }

   @FunctionalInterface
   public interface Unload {
      void onChunkUnload(ServerLevel var1, LevelChunk var2);
   }
}
