package net.fabricmc.fabric.api.client.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;

public final class ClientConfigurationConnectionEvents {
   public static final Event<ClientConfigurationConnectionEvents.Init> INIT = EventFactory.createArrayBacked(
      ClientConfigurationConnectionEvents.Init.class, callbacks -> (listener, client) -> {
         for (ClientConfigurationConnectionEvents.Init callback : callbacks) {
            callback.onConfigurationInit(listener, client);
         }
      }
   );
   public static final Event<ClientConfigurationConnectionEvents.Start> START = EventFactory.createArrayBacked(
      ClientConfigurationConnectionEvents.Start.class, callbacks -> (listener, client) -> {
         for (ClientConfigurationConnectionEvents.Start callback : callbacks) {
            callback.onConfigurationStart(listener, client);
         }
      }
   );
   public static final Event<ClientConfigurationConnectionEvents.Complete> COMPLETE = EventFactory.createArrayBacked(
      ClientConfigurationConnectionEvents.Complete.class, callbacks -> (listener, client) -> {
         for (ClientConfigurationConnectionEvents.Complete callback : callbacks) {
            callback.onConfigurationComplete(listener, client);
         }
      }
   );
   public static final Event<ClientConfigurationConnectionEvents.Disconnect> DISCONNECT = EventFactory.createArrayBacked(
      ClientConfigurationConnectionEvents.Disconnect.class, callbacks -> (listener, client) -> {
         for (ClientConfigurationConnectionEvents.Disconnect callback : callbacks) {
            callback.onConfigurationDisconnect(listener, client);
         }
      }
   );
   @Deprecated
   public static final Event<ClientConfigurationConnectionEvents.Ready> READY = EventFactory.createArrayBacked(
      ClientConfigurationConnectionEvents.Ready.class, callbacks -> (listener, client) -> {
         for (ClientConfigurationConnectionEvents.Ready callback : callbacks) {
            callback.onConfigurationReady(listener, client);
         }
      }
   );

   private ClientConfigurationConnectionEvents() {
   }

   @FunctionalInterface
   public interface Complete {
      void onConfigurationComplete(ClientConfigurationPacketListenerImpl var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface Disconnect {
      void onConfigurationDisconnect(ClientConfigurationPacketListenerImpl var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface Init {
      void onConfigurationInit(ClientConfigurationPacketListenerImpl var1, Minecraft var2);
   }

   @Deprecated
   @FunctionalInterface
   public interface Ready {
      void onConfigurationReady(ClientConfigurationPacketListenerImpl var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface Start {
      void onConfigurationStart(ClientConfigurationPacketListenerImpl var1, Minecraft var2);
   }
}
