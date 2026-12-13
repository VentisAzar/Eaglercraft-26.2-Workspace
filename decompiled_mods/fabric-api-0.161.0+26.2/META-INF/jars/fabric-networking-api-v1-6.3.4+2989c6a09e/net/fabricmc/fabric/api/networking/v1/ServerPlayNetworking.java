package net.fabricmc.fabric.api.networking.v1;

import java.util.Objects;
import java.util.Set;
import net.fabricmc.fabric.api.networking.v1.context.PacketContext;
import net.fabricmc.fabric.impl.networking.server.ServerNetworkingImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public final class ServerPlayNetworking {
   public static <T extends CustomPacketPayload> boolean registerGlobalReceiver(Type<T> type, ServerPlayNetworking.PlayPayloadHandler<T> handler) {
      return ServerNetworkingImpl.PLAY.registerGlobalReceiver(type.id(), handler);
   }

   public static ServerPlayNetworking.@Nullable PlayPayloadHandler<?> unregisterGlobalReceiver(Identifier id) {
      return ServerNetworkingImpl.PLAY.unregisterGlobalReceiver(id);
   }

   public static Set<Identifier> getGlobalReceivers() {
      return ServerNetworkingImpl.PLAY.getChannels();
   }

   public static <T extends CustomPacketPayload> boolean registerReceiver(
      ServerGamePacketListenerImpl packetListener, Type<T> type, ServerPlayNetworking.PlayPayloadHandler<T> handler
   ) {
      return ServerNetworkingImpl.getAddon(packetListener).registerChannel(type.id(), handler);
   }

   public static ServerPlayNetworking.@Nullable PlayPayloadHandler<?> unregisterReceiver(ServerGamePacketListenerImpl packetListener, Identifier id) {
      return ServerNetworkingImpl.getAddon(packetListener).unregisterChannel(id);
   }

   public static Set<Identifier> getReceived(ServerPlayer player) {
      Objects.requireNonNull(player, "Server player cannot be null");
      return getReceived(player.connection);
   }

   public static Set<Identifier> getReceived(ServerGamePacketListenerImpl listener) {
      Objects.requireNonNull(listener, "Server game packet listener cannot be null");
      return ServerNetworkingImpl.getAddon(listener).getReceivableChannels();
   }

   public static Set<Identifier> getSendable(ServerPlayer player) {
      Objects.requireNonNull(player, "Server player cannot be null");
      return getSendable(player.connection);
   }

   public static Set<Identifier> getSendable(ServerGamePacketListenerImpl listener) {
      Objects.requireNonNull(listener, "Server game packet listener cannot be null");
      return ServerNetworkingImpl.getAddon(listener).getSendableChannels();
   }

   public static boolean canSend(ServerPlayer player, Identifier channelName) {
      Objects.requireNonNull(player, "Server player cannot be null");
      return canSend(player.connection, channelName);
   }

   public static boolean canSend(ServerPlayer player, Type<?> type) {
      Objects.requireNonNull(player, "Server player cannot be null");
      return canSend(player.connection, type.id());
   }

   public static boolean canSend(ServerGamePacketListenerImpl listener, Identifier channelName) {
      Objects.requireNonNull(listener, "Server game packet listener cannot be null");
      Objects.requireNonNull(channelName, "Channel name cannot be null");
      return ServerNetworkingImpl.getAddon(listener).getSendableChannels().contains(channelName);
   }

   public static boolean canSend(ServerGamePacketListenerImpl listener, Type<?> type) {
      Objects.requireNonNull(listener, "Server game packet listener cannot be null");
      Objects.requireNonNull(type, "Packet type cannot be null");
      return ServerNetworkingImpl.getAddon(listener).getSendableChannels().contains(type.id());
   }

   public static <T extends CustomPacketPayload> Packet<ClientCommonPacketListener> createClientboundPacket(T packet) {
      return ServerNetworkingImpl.createClientboundPacket(packet);
   }

   public static PacketSender getSender(ServerPlayer player) {
      Objects.requireNonNull(player, "Server player cannot be null");
      return getSender(player.connection);
   }

   public static PacketSender getSender(ServerGamePacketListenerImpl listener) {
      Objects.requireNonNull(listener, "Server game packet listener cannot be null");
      return ServerNetworkingImpl.getAddon(listener);
   }

   public static void send(ServerPlayer player, CustomPacketPayload payload) {
      Objects.requireNonNull(player, "Server player cannot be null");
      Objects.requireNonNull(payload, "Payload cannot be null");
      Objects.requireNonNull(payload.type(), "CustomPacketPayload#type() cannot return null for payload class: " + payload.getClass());
      player.connection.send(createClientboundPacket(payload));
   }

   public static void reconfigure(ServerPlayer player) {
      Objects.requireNonNull(player, "Server player cannot be null");
      reconfigure(player.connection);
   }

   public static void reconfigure(ServerGamePacketListenerImpl listener) {
      Objects.requireNonNull(listener, "Server game packet listener cannot be null");
      ServerNetworkingImpl.getAddon(listener).reconfigure();
   }

   private ServerPlayNetworking() {
   }

   @NonExtendable
   public interface Context {
      MinecraftServer server();

      ServerPlayer player();

      PacketSender responseSender();

      default PacketContext packetContext() {
         return this.player().connection.getPacketContext();
      }
   }

   @FunctionalInterface
   public interface PlayPayloadHandler<T extends CustomPacketPayload> {
      void receive(T var1, ServerPlayNetworking.Context var2);
   }
}
