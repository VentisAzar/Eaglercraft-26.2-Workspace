package net.fabricmc.fabric.api.client.networking.v1;

import io.netty.channel.ChannelFutureListener;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public final class ClientLoginNetworking {
   public static boolean registerGlobalReceiver(Identifier channelName, ClientLoginNetworking.LoginQueryRequestHandler queryHandler) {
      return ClientNetworkingImpl.LOGIN.registerGlobalReceiver(channelName, queryHandler);
   }

   public static ClientLoginNetworking.@Nullable LoginQueryRequestHandler unregisterGlobalReceiver(Identifier channelName) {
      return ClientNetworkingImpl.LOGIN.unregisterGlobalReceiver(channelName);
   }

   public static Set<Identifier> getGlobalReceivers() {
      return ClientNetworkingImpl.LOGIN.getChannels();
   }

   public static boolean registerReceiver(Identifier channelName, ClientLoginNetworking.LoginQueryRequestHandler queryHandler) throws IllegalStateException {
      Connection connection = ClientNetworkingImpl.getLoginConnection();
      if (connection != null) {
         PacketListener packetListener = connection.getPacketListener();
         if (packetListener instanceof ClientHandshakePacketListenerImpl) {
            return ClientNetworkingImpl.getAddon((ClientHandshakePacketListenerImpl)packetListener).registerChannel(channelName, queryHandler);
         }
      }

      throw new IllegalStateException("Cannot register receiver while client is not logging in!");
   }

   public static ClientLoginNetworking.@Nullable LoginQueryRequestHandler unregisterReceiver(Identifier channelName) throws IllegalStateException {
      Connection connection = ClientNetworkingImpl.getLoginConnection();
      if (connection != null) {
         PacketListener packetListener = connection.getPacketListener();
         if (packetListener instanceof ClientHandshakePacketListenerImpl) {
            return ClientNetworkingImpl.getAddon((ClientHandshakePacketListenerImpl)packetListener).unregisterChannel(channelName);
         }
      }

      throw new IllegalStateException("Cannot unregister receiver while client is not logging in!");
   }

   private ClientLoginNetworking() {
   }

   @FunctionalInterface
   public interface LoginQueryRequestHandler {
      CompletableFuture<@Nullable FriendlyByteBuf> receive(
         Minecraft var1, ClientHandshakePacketListenerImpl var2, FriendlyByteBuf var3, Consumer<ChannelFutureListener> var4
      );
   }
}
