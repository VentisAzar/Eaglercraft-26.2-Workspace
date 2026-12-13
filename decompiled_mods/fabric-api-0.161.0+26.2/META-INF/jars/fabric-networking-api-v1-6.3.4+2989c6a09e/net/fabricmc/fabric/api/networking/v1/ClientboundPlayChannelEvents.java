package net.fabricmc.fabric.api.networking.v1;

import java.util.List;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

public final class ClientboundPlayChannelEvents {
   public static final Event<ClientboundPlayChannelEvents.Register> REGISTER = EventFactory.createArrayBacked(
      ClientboundPlayChannelEvents.Register.class, callbacks -> (listener, sender, server, channels) -> {
         for (ClientboundPlayChannelEvents.Register callback : callbacks) {
            callback.onChannelRegister(listener, sender, server, channels);
         }
      }
   );
   public static final Event<ClientboundPlayChannelEvents.Unregister> UNREGISTER = EventFactory.createArrayBacked(
      ClientboundPlayChannelEvents.Unregister.class, callbacks -> (listener, sender, server, channels) -> {
         for (ClientboundPlayChannelEvents.Unregister callback : callbacks) {
            callback.onChannelUnregister(listener, sender, server, channels);
         }
      }
   );

   private ClientboundPlayChannelEvents() {
   }

   @FunctionalInterface
   public interface Register {
      void onChannelRegister(ServerGamePacketListenerImpl var1, PacketSender var2, MinecraftServer var3, List<Identifier> var4);
   }

   @FunctionalInterface
   public interface Unregister {
      void onChannelUnregister(ServerGamePacketListenerImpl var1, PacketSender var2, MinecraftServer var3, List<Identifier> var4);
   }
}
