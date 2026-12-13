package net.fabricmc.fabric.api.client.networking.v1;

import java.util.List;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.Identifier;

public final class ServerboundPlayChannelEvents {
   public static final Event<ServerboundPlayChannelEvents.Register> REGISTER = EventFactory.createArrayBacked(
      ServerboundPlayChannelEvents.Register.class, callbacks -> (listener, sender, client, channels) -> {
         for (ServerboundPlayChannelEvents.Register callback : callbacks) {
            callback.onChannelRegister(listener, sender, client, channels);
         }
      }
   );
   public static final Event<ServerboundPlayChannelEvents.Unregister> UNREGISTER = EventFactory.createArrayBacked(
      ServerboundPlayChannelEvents.Unregister.class, callbacks -> (listener, sender, client, channels) -> {
         for (ServerboundPlayChannelEvents.Unregister callback : callbacks) {
            callback.onChannelUnregister(listener, sender, client, channels);
         }
      }
   );

   private ServerboundPlayChannelEvents() {
   }

   @FunctionalInterface
   public interface Register {
      void onChannelRegister(ClientPacketListener var1, PacketSender var2, Minecraft var3, List<Identifier> var4);
   }

   @FunctionalInterface
   public interface Unregister {
      void onChannelUnregister(ClientPacketListener var1, PacketSender var2, Minecraft var3, List<Identifier> var4);
   }
}
