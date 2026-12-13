package net.fabricmc.fabric.api.client.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;

public final class ClientPlayConnectionEvents {
   public static final Event<ClientPlayConnectionEvents.Init> INIT = EventFactory.createArrayBacked(
      ClientPlayConnectionEvents.Init.class, callbacks -> (listener, client) -> {
         for (ClientPlayConnectionEvents.Init callback : callbacks) {
            callback.onPlayInit(listener, client);
         }
      }
   );
   public static final Event<ClientPlayConnectionEvents.Join> JOIN = EventFactory.createArrayBacked(
      ClientPlayConnectionEvents.Join.class, callbacks -> (listener, sender, client) -> {
         for (ClientPlayConnectionEvents.Join callback : callbacks) {
            callback.onPlayReady(listener, sender, client);
         }
      }
   );
   public static final Event<ClientPlayConnectionEvents.Disconnect> DISCONNECT = EventFactory.createArrayBacked(
      ClientPlayConnectionEvents.Disconnect.class, callbacks -> (listener, client) -> {
         for (ClientPlayConnectionEvents.Disconnect callback : callbacks) {
            callback.onPlayDisconnect(listener, client);
         }
      }
   );

   private ClientPlayConnectionEvents() {
   }

   @FunctionalInterface
   public interface Disconnect {
      void onPlayDisconnect(ClientPacketListener var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface Init {
      void onPlayInit(ClientPacketListener var1, Minecraft var2);
   }

   @FunctionalInterface
   public interface Join {
      void onPlayReady(ClientPacketListener var1, PacketSender var2, Minecraft var3);
   }
}
