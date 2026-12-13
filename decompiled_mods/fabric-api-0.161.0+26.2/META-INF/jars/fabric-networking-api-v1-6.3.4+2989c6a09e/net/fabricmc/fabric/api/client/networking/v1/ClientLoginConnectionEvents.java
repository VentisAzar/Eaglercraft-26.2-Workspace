package net.fabricmc.fabric.api.client.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;

public final class ClientLoginConnectionEvents {
   public static final Event<ClientLoginConnectionEvents.Init> INIT = EventFactory.createArrayBacked(
      ClientLoginConnectionEvents.Init.class, callbacks -> (listener, client) -> {
         for (ClientLoginConnectionEvents.Init callback : callbacks) {
            callback.onLoginStart(listener, client);
         }
      }
   );
   public static final Event<ClientLoginConnectionEvents.QueryStart> QUERY_START = EventFactory.createArrayBacked(
      ClientLoginConnectionEvents.QueryStart.class, callbacks -> (listener, client) -> {
         for (ClientLoginConnectionEvents.QueryStart callback : callbacks) {
            callback.onLoginQueryStart(listener, client);
         }
      }
   );
   public static final Event<ClientLoginConnectionEvents.Disconnect> DISCONNECT = EventFactory.createArrayBacked(
      ClientLoginConnectionEvents.Disconnect.class, callbacks -> (listener, client) -> {
         for (ClientLoginConnectionEvents.Disconnect callback : callbacks) {
            callback.onLoginDisconnect(listener, client);
         }
      }
   );

   private ClientLoginConnectionEvents() {
   }

   @FunctionalInterface
   public interface Disconnect {
      void onLoginDisconnect(ClientHandshakePacketListenerImpl var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface Init {
      void onLoginStart(ClientHandshakePacketListenerImpl var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface QueryStart {
      void onLoginQueryStart(ClientHandshakePacketListenerImpl var1, Minecraft var2);
   }
}
