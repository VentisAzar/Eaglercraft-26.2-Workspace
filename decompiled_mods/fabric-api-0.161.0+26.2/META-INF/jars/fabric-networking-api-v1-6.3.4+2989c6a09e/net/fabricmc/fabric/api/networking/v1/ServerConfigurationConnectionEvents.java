package net.fabricmc.fabric.api.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public final class ServerConfigurationConnectionEvents {
   public static final Event<ServerConfigurationConnectionEvents.Configure> BEFORE_CONFIGURE = EventFactory.createArrayBacked(
      ServerConfigurationConnectionEvents.Configure.class, callbacks -> (listener, server) -> {
         for (ServerConfigurationConnectionEvents.Configure callback : callbacks) {
            callback.onSendConfiguration(listener, server);
         }
      }
   );
   public static final Event<ServerConfigurationConnectionEvents.Configure> CONFIGURE = EventFactory.createArrayBacked(
      ServerConfigurationConnectionEvents.Configure.class, callbacks -> (listener, server) -> {
         for (ServerConfigurationConnectionEvents.Configure callback : callbacks) {
            callback.onSendConfiguration(listener, server);
         }
      }
   );
   public static final Event<ServerConfigurationConnectionEvents.Disconnect> DISCONNECT = EventFactory.createArrayBacked(
      ServerConfigurationConnectionEvents.Disconnect.class, callbacks -> (handler, server) -> {
         for (ServerConfigurationConnectionEvents.Disconnect callback : callbacks) {
            callback.onConfigureDisconnect(handler, server);
         }
      }
   );

   private ServerConfigurationConnectionEvents() {
   }

   @FunctionalInterface
   public interface Configure {
      void onSendConfiguration(ServerConfigurationPacketListenerImpl var1, MinecraftServer var2);
   }

   @FunctionalInterface
   public interface Disconnect {
      void onConfigureDisconnect(ServerConfigurationPacketListenerImpl var1, MinecraftServer var2);
   }
}
