package net.fabricmc.fabric.api.client.networking.v1;

import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.impl.networking.client.ClientConfigurationNetworkAddon;
import net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public final class ClientConfigurationNetworking {
   public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(
      Type<T> type, ClientConfigurationNetworking.ConfigurationPayloadHandler<T> handler
   ) {
      return ClientNetworkingImpl.CONFIGURATION.registerGlobalReceiver(type.id(), handler);
   }

   public static ClientConfigurationNetworking.@Nullable ConfigurationPayloadHandler<?> unregisterGlobalReceiver(Type<?> type) {
      return ClientNetworkingImpl.CONFIGURATION.unregisterGlobalReceiver(type.id());
   }

   public static Set<Identifier> getGlobalReceivers() {
      return ClientNetworkingImpl.CONFIGURATION.getChannels();
   }

   public static <T extends CustomPacketPayload> boolean registerReceiver(Type<T> type, ClientConfigurationNetworking.ConfigurationPayloadHandler<T> handler) {
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         return addon.registerChannel(type.id(), handler);
      } else {
         throw new IllegalStateException("Cannot register receiver while not configuring!");
      }
   }

   public static ClientConfigurationNetworking.@Nullable ConfigurationPayloadHandler<?> unregisterReceiver(Identifier id) {
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         return addon.unregisterChannel(id);
      } else {
         throw new IllegalStateException("Cannot unregister receiver while not configuring!");
      }
   }

   public static Set<Identifier> getReceived() throws IllegalStateException {
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         return addon.getReceivableChannels();
      } else {
         throw new IllegalStateException("Cannot get a list of channels the client can receive packets on while not configuring!");
      }
   }

   public static Set<Identifier> getSendable() throws IllegalStateException {
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         return addon.getSendableChannels();
      } else {
         throw new IllegalStateException("Cannot get a list of channels the server can receive packets on while not configuring!");
      }
   }

   public static boolean canSend(Identifier channelName) throws IllegalArgumentException {
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         return addon.getSendableChannels().contains(channelName);
      } else {
         throw new IllegalStateException("Cannot get a list of channels the server can receive packets on while not configuring!");
      }
   }

   public static boolean canSend(Type<?> type) {
      return canSend(type.id());
   }

   public static PacketSender getSender() throws IllegalStateException {
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         return addon;
      } else {
         throw new IllegalStateException("Cannot get PacketSender while not configuring!");
      }
   }

   public static void send(CustomPacketPayload payload) {
      Objects.requireNonNull(payload, "Payload cannot be null");
      Objects.requireNonNull(payload.type(), "CustomPacketPayload#type() cannot return null for payload class: " + payload.getClass());
      ClientConfigurationNetworkAddon addon = ClientNetworkingImpl.getClientConfigurationAddon();
      if (addon != null) {
         addon.sendPacket(payload);
      } else {
         throw new IllegalStateException("Cannot send packet while not configuring!");
      }
   }

   private ClientConfigurationNetworking() {
   }

   @FunctionalInterface
   public interface ConfigurationPayloadHandler<T extends CustomPacketPayload> {
      void receive(T var1, ClientConfigurationNetworking.Context var2);
   }

   @NonExtendable
   public interface Context {
      Minecraft client();

      ClientConfigurationPacketListenerImpl packetListener();

      PacketSender responseSender();

      default PacketContext packetContext() {
         return this.packetListener().getPacketContext();
      }
   }
}
