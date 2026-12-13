package net.fabricmc.fabric.api.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;

public final class ServerLoginConnectionEvents {
   public static final Event<ServerLoginConnectionEvents.Init> INIT = EventFactory.createArrayBacked(
      ServerLoginConnectionEvents.Init.class, callbacks -> (listener, server) -> {
         for (ServerLoginConnectionEvents.Init callback : callbacks) {
            callback.onLoginInit(listener, server);
         }
      }
   );
   public static final Event<ServerLoginConnectionEvents.QueryStart> QUERY_START = EventFactory.createArrayBacked(
      ServerLoginConnectionEvents.QueryStart.class, callbacks -> (listener, server, sender, synchronizer) -> {
         for (ServerLoginConnectionEvents.QueryStart callback : callbacks) {
            callback.onLoginStart(listener, server, sender, synchronizer);
         }
      }
   );
   public static final Event<ServerLoginConnectionEvents.Disconnect> DISCONNECT = EventFactory.createArrayBacked(
      ServerLoginConnectionEvents.Disconnect.class, callbacks -> (listener, server) -> {
         for (ServerLoginConnectionEvents.Disconnect callback : callbacks) {
            callback.onLoginDisconnect(listener, server);
         }
      }
   );

   private ServerLoginConnectionEvents() {
   }

   @FunctionalInterface
   public interface Disconnect {
      void onLoginDisconnect(ServerLoginPacketListenerImpl var1, MinecraftServer var2);
   }

   @FunctionalInterface
   public interface Init {
      void onLoginInit(ServerLoginPacketListenerImpl var1, MinecraftServer var2);
   }

   @FunctionalInterface
   public interface QueryStart {
      void onLoginStart(ServerLoginPacketListenerImpl var1, MinecraftServer var2, LoginPacketSender var3, ServerLoginNetworking.LoginSynchronizer var4);
   }
}
