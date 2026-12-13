package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

public final class ServerLevelEvents {
   public static final Event<ServerLevelEvents.Load> LOAD = EventFactory.createArrayBacked(ServerLevelEvents.Load.class, callbacks -> (server, level) -> {
      for (ServerLevelEvents.Load callback : callbacks) {
         callback.onLevelLoad(server, level);
      }
   });
   public static final Event<ServerLevelEvents.Unload> UNLOAD = EventFactory.createArrayBacked(
      ServerLevelEvents.Unload.class, callbacks -> (server, level) -> {
         for (ServerLevelEvents.Unload callback : callbacks) {
            callback.onLevelUnload(server, level);
         }
      }
   );

   private ServerLevelEvents() {
   }

   @FunctionalInterface
   public interface Load {
      void onLevelLoad(MinecraftServer var1, ServerLevel var2);
   }

   @FunctionalInterface
   public interface Unload {
      void onLevelUnload(MinecraftServer var1, ServerLevel var2);
   }
}
