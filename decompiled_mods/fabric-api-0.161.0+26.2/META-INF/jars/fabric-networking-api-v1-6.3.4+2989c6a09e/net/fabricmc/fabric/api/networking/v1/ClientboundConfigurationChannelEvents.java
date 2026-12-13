package net.fabricmc.fabric.api.networking.v1;

import java.util.List;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

public final class ClientboundConfigurationChannelEvents {
   public static final Event<ClientboundConfigurationChannelEvents.Register> REGISTER = EventFactory.createArrayBacked(
      ClientboundConfigurationChannelEvents.Register.class, callbacks -> (listener, sender, server, channels) -> {
         for (ClientboundConfigurationChannelEvents.Register callback : callbacks) {
            callback.onChannelRegister(listener, sender, server, channels);
         }
      }
   );
   public static final Event<ClientboundConfigurationChannelEvents.Unregister> UNREGISTER = EventFactory.createArrayBacked(
      ClientboundConfigurationChannelEvents.Unregister.class, callbacks -> (listener, sender, server, channels) -> {
         for (ClientboundConfigurationChannelEvents.Unregister callback : callbacks) {
            callback.onChannelUnregister(listener, sender, server, channels);
         }
      }
   );

   private ClientboundConfigurationChannelEvents() {
   }

   @FunctionalInterface
   public interface Register {
      void onChannelRegister(ServerConfigurationPacketListenerImpl var1, PacketSender var2, MinecraftServer var3, List<Identifier> var4);
   }

   @FunctionalInterface
   public interface Unregister {
      void onChannelUnregister(ServerConfigurationPacketListenerImpl var1, PacketSender var2, MinecraftServer var3, List<Identifier> var4);
   }
}
