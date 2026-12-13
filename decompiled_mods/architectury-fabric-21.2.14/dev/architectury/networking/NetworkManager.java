package dev.architectury.networking;

import dev.architectury.impl.NetworkAggregator;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.networking.fabric.NetworkManagerImpl;
import dev.architectury.networking.transformers.PacketCollector;
import dev.architectury.networking.transformers.PacketSink;
import dev.architectury.networking.transformers.PacketTransformer;
import dev.architectury.networking.transformers.SinglePacketCollector;
import dev.architectury.utils.Env;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public final class NetworkManager {
   public static <T extends CustomPacketPayload> void registerS2CPayloadType(Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
      NetworkAggregator.registerS2CType(type, codec, List.of());
   }

   public static <T extends CustomPacketPayload> void registerS2CPayloadType(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, List<PacketTransformer> packetTransformers
   ) {
      NetworkAggregator.registerS2CType(type, codec, packetTransformers);
   }

   public static <T extends CustomPacketPayload> void registerReceiver(
      NetworkManager.Side side, Type<T> id, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver
   ) {
      registerReceiver(side, id, codec, Collections.emptyList(), receiver);
   }

   public static <T extends CustomPacketPayload> void registerReceiver(
      NetworkManager.Side side,
      Type<T> id,
      StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
      List<PacketTransformer> packetTransformers,
      NetworkManager.NetworkReceiver<T> receiver
   ) {
      NetworkAggregator.registerReceiver(side, id, codec, packetTransformers, receiver);
   }

   public static <T extends CustomPacketPayload> void registerS2C(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver
   ) {
      registerReceiver(s2c(), type, codec, receiver);
   }

   public static <T extends CustomPacketPayload> void registerC2S(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver
   ) {
      registerReceiver(c2s(), type, codec, receiver);
   }

   public static <T extends CustomPacketPayload> Packet<?> toPacket(NetworkManager.Side side, T payload, RegistryAccess access) {
      SinglePacketCollector sink = new SinglePacketCollector(null);
      collectPackets(sink, side, payload, access);
      return sink.getPacket();
   }

   public static <T extends CustomPacketPayload> List<Packet<?>> toPackets(NetworkManager.Side side, T payload, RegistryAccess access) {
      PacketCollector sink = new PacketCollector(null);
      collectPackets(sink, side, payload, access);
      return sink.collect();
   }

   public static <T extends CustomPacketPayload> void collectPackets(PacketSink sink, NetworkManager.Side side, T payload, RegistryAccess access) {
      NetworkAggregator.collectPackets(sink, side, payload, access);
   }

   public static <T extends CustomPacketPayload> void sendToPlayer(ServerPlayer player, T payload) {
      collectPackets(PacketSink.ofPlayer(player), s2c(), payload, player.registryAccess());
   }

   public static <T extends CustomPacketPayload> void sendToPlayers(Iterable<ServerPlayer> players, T payload) {
      Iterator<ServerPlayer> iterator = players.iterator();
      if (iterator.hasNext()) {
         collectPackets(PacketSink.ofPlayers(players), s2c(), payload, iterator.next().registryAccess());
      }
   }

   @ExpectPlatform
   @Transformed
   public static <T extends CustomPacketPayload> void sendToServer(T payload) {
      NetworkManagerImpl.sendToServer(payload);
   }

   @ExpectPlatform
   @Transformed
   public static boolean canServerReceive(Identifier id) {
      return NetworkManagerImpl.canServerReceive(id);
   }

   @ExpectPlatform
   @Transformed
   public static boolean canPlayerReceive(ServerPlayer player, Identifier id) {
      return NetworkManagerImpl.canPlayerReceive(player, id);
   }

   public static boolean canServerReceive(Type<?> type) {
      return canServerReceive(type.id());
   }

   public static boolean canPlayerReceive(ServerPlayer player, Type<?> type) {
      return canPlayerReceive(player, type.id());
   }

   @ExpectPlatform
   @Transformed
   public static Packet<ClientGamePacketListener> createAddEntityPacket(Entity entity, ServerEntity serverEntity) {
      return NetworkManagerImpl.createAddEntityPacket(entity, serverEntity);
   }

   @ExpectPlatform
   @Transformed
   private static NetworkAggregator.Adaptor getAdaptor() {
      return NetworkManagerImpl.getAdaptor();
   }

   public static NetworkManager.Side s2c() {
      return NetworkManager.Side.S2C;
   }

   public static NetworkManager.Side c2s() {
      return NetworkManager.Side.C2S;
   }

   @FunctionalInterface
   public interface NetworkReceiver<T> {
      void receive(T var1, NetworkManager.PacketContext var2);
   }

   public interface PacketContext {
      Player getPlayer();

      void queue(Runnable var1);

      Env getEnvironment();

      RegistryAccess registryAccess();

      default EnvType getEnv() {
         return this.getEnvironment().toPlatform();
      }
   }

   public enum Side {
      S2C,
      C2S;
   }
}
