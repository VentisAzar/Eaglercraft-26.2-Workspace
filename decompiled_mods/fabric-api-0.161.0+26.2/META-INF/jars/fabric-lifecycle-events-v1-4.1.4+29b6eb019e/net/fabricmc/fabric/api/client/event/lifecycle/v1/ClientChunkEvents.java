package net.fabricmc.fabric.api.client.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.chunk.LevelChunk;

public final class ClientChunkEvents {
   public static final Event<ClientChunkEvents.Load> CHUNK_LOAD = EventFactory.createArrayBacked(
      ClientChunkEvents.Load.class, callbacks -> (clientLevel, chunk) -> {
         for (ClientChunkEvents.Load callback : callbacks) {
            callback.onChunkLoad(clientLevel, chunk);
         }
      }
   );
   public static final Event<ClientChunkEvents.Unload> CHUNK_UNLOAD = EventFactory.createArrayBacked(
      ClientChunkEvents.Unload.class, callbacks -> (clientLevel, chunk) -> {
         for (ClientChunkEvents.Unload callback : callbacks) {
            callback.onChunkUnload(clientLevel, chunk);
         }
      }
   );

   private ClientChunkEvents() {
   }

   @FunctionalInterface
   public interface Load {
      void onChunkLoad(ClientLevel var1, LevelChunk var2);
   }

   @FunctionalInterface
   public interface Unload {
      void onChunkUnload(ClientLevel var1, LevelChunk var2);
   }
}
