package net.fabricmc.fabric.api.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public final class ServerPlayConnectionEvents {
   public static final Event<ServerPlayConnectionEvents.Init> INIT = EventFactory.createArrayBacked(
      ServerPlayConnectionEvents.Init.class, callbacks -> (listener, server) -> {
         for (ServerPlayConnectionEvents.Init callback : callbacks) {
            callback.onPlayInit(listener, server);
         }
      }
   );
   public static final Event<ServerPlayConnectionEvents.Join> JOIN = EventFactory.createArrayBacked(
      ServerPlayConnectionEvents.Join.class, callbacks -> (listener, sender, server) -> {
         for (ServerPlayConnectionEvents.Join callback : callbacks) {
            callback.onPlayReady(listener, sender, server);
         }
      }
   );
   public static final Event<ServerPlayConnectionEvents.Disconnect> DISCONNECT = EventFactory.createArrayBacked(
      ServerPlayConnectionEvents.Disconnect.class, callbacks -> (listener, server) -> {
         for (ServerPlayConnectionEvents.Disconnect callback : callbacks) {
            callback.onPlayDisconnect(listener, server);
         }
      }
   );

   private ServerPlayConnectionEvents() {
   }

   @FunctionalInterface
   public interface Disconnect {
      void onPlayDisconnect(ServerGamePacketListenerImpl var1, MinecraftServer var2);
   }

   @FunctionalInterface
   public interface Init {
      void onPlayInit(ServerGamePacketListenerImpl var1, MinecraftServer var2);
   }

   @FunctionalInterface
   public interface Join {
      void onPlayReady(ServerGamePacketListenerImpl var1, PacketSender var2, MinecraftServer var3);
   }
}
