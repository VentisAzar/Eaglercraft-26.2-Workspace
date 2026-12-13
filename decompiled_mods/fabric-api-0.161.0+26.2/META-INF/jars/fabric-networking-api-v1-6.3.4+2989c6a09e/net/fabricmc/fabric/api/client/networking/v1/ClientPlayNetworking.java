package net.fabricmc.fabric.api.client.networking.v1;

import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.impl.networking.client.ClientNetworkingImpl;
import net.fabricmc.fabric.impl.networking.client.ClientPlayNetworkAddon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public final class ClientPlayNetworking {
   public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(Type<T> type, ClientPlayNetworking.PlayPayloadHandler<T> handler) {
      return ClientNetworkingImpl.PLAY.registerGlobalReceiver(type.id(), handler);
   }

   public static ClientPlayNetworking.@Nullable PlayPayloadHandler<?> unregisterGlobalReceiver(Identifier id) {
      return ClientNetworkingImpl.PLAY.unregisterGlobalReceiver(id);
   }

   public static Set<Identifier> getGlobalReceivers() {
      return ClientNetworkingImpl.PLAY.getChannels();
   }

   public static <T extends CustomPacketPayload> boolean registerReceiver(Type<T> type, ClientPlayNetworking.PlayPayloadHandler<T> handler) {
      ClientPlayNetworkAddon addon = ClientNetworkingImpl.getClientPlayAddon();
      if (addon != null) {
         return addon.registerChannel(type.id(), handler);
      } else {
         throw new IllegalStateException("Cannot register receiver while not in game!");
      }
   }

   public static ClientPlayNetworking.@Nullable PlayPayloadHandler<?> unregisterReceiver(Identifier id) {
      ClientPlayNetworkAddon addon = ClientNetworkingImpl.getClientPlayAddon();
      if (addon != null) {
         return addon.unregisterChannel(id);
      } else {
         throw new IllegalStateException("Cannot unregister receiver while not in game!");
      }
   }

   public static Set<Identifier> getReceived() throws IllegalStateException {
      ClientPlayNetworkAddon addon = ClientNetworkingImpl.getClientPlayAddon();
      if (addon != null) {
         return addon.getReceivableChannels();
      } else {
         throw new IllegalStateException("Cannot get a list of channels the client can receive packets on while not in game!");
      }
   }

   public static Set<Identifier> getSendable() throws IllegalStateException {
      ClientPlayNetworkAddon addon = ClientNetworkingImpl.getClientPlayAddon();
      if (addon != null) {
         return addon.getSendableChannels();
      } else {
         throw new IllegalStateException("Cannot get a list of channels the server can receive packets on while not in game!");
      }
   }

   public static boolean canSend(Identifier channelName) throws IllegalArgumentException {
      return Minecraft.getInstance().getConnection() != null
         ? ClientNetworkingImpl.getAddon(Minecraft.getInstance().getConnection()).getSendableChannels().contains(channelName)
         : false;
   }

   public static boolean canSend(Type<?> type) {
      return canSend(type.id());
   }

   public static <T extends CustomPacketPayload> Packet<ServerCommonPacketListener> createServerboundPacket(T packet) {
      return ClientNetworkingImpl.createServerboundPacket(packet);
   }

   public static PacketSender getSender() throws IllegalStateException {
      if (Minecraft.getInstance().getConnection() != null) {
         return ClientNetworkingImpl.getAddon(Minecraft.getInstance().getConnection());
      } else {
         throw new IllegalStateException("Cannot get payload sender when not in game!");
      }
   }

   public static void send(CustomPacketPayload payload) {
      Objects.requireNonNull(payload, "Payload cannot be null");
      Objects.requireNonNull(payload.type(), "CustomPacketPayload#type() cannot return null for payload class: " + payload.getClass());
      if (Minecraft.getInstance().getConnection() != null) {
         Minecraft.getInstance().getConnection().send(createServerboundPacket(payload));
      } else {
         throw new IllegalStateException("Cannot send packets when not in game!");
      }
   }

   private ClientPlayNetworking() {
   }

   @NonExtendable
   public interface Context {
      Minecraft client();

      LocalPlayer player();

      PacketSender responseSender();

      default PacketContext packetContext() {
         return Objects.requireNonNull(this.client().getConnection(), "this.client().getConnection() is null!").getPacketContext();
      }
   }

   @FunctionalInterface
   public interface PlayPayloadHandler<T extends CustomPacketPayload> {
      void receive(T var1, ClientPlayNetworking.Context var2);
   }
}
