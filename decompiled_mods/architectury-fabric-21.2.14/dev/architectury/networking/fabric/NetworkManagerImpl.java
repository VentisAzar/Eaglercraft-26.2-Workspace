package dev.architectury.networking.fabric;

import com.mojang.logging.LogUtils;
import dev.architectury.impl.NetworkAggregator;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.SpawnEntityPacket;
import dev.architectury.networking.client.fabric.ClientNetworkManagerImpl;
import dev.architectury.networking.transformers.PacketSink;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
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
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

public class NetworkManagerImpl {
   private static final Logger LOGGER = LogUtils.getLogger();

   public static NetworkAggregator.Adaptor getAdaptor() {
      return new NetworkAggregator.Adaptor() {
         @Override
         public <T extends CustomPacketPayload> void registerC2S(
            Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver
         ) {
            NetworkManagerImpl.LOGGER.info("Registering C2S receiver with id {}", type.id());
            PayloadTypeRegistry.serverboundPlay().register(type, codec);
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, fabricContext) -> {
               NetworkManager.PacketContext context = NetworkManagerImpl.context(fabricContext.player(), fabricContext.server(), false);
               receiver.receive((T)payload, context);
            });
         }

         @Override
         public <T extends CustomPacketPayload> void registerS2C(
            Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkManager.NetworkReceiver<T> receiver
         ) {
            PayloadTypeRegistry.clientboundPlay().register(type, codec);
            if (Platform.getEnvironment() == Env.CLIENT) {
               ClientNetworkManagerImpl.registerS2C(type, codec, receiver);
            }
         }

         @Override
         public <T extends CustomPacketPayload> Packet<?> toC2SPacket(T payload) {
            return ClientPlayNetworking.createServerboundPacket(payload);
         }

         @Override
         public <T extends CustomPacketPayload> Packet<?> toS2CPacket(T payload) {
            return ServerPlayNetworking.createClientboundPacket(payload);
         }

         @Override
         public <T extends CustomPacketPayload> void registerS2CType(Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            PayloadTypeRegistry.clientboundPlay().register(type, codec);
         }
      };
   }

   public static NetworkManager.PacketContext context(final Player player, final BlockableEventLoop<?> taskQueue, final boolean client) {
      return new NetworkManager.PacketContext() {
         @Override
         public Player getPlayer() {
            return player;
         }

         @Override
         public void queue(Runnable runnable) {
            taskQueue.execute(runnable);
         }

         @Override
         public Env getEnvironment() {
            return client ? Env.CLIENT : Env.SERVER;
         }

         @Override
         public RegistryAccess registryAccess() {
            return player.registryAccess();
         }
      };
   }

   @Environment(EnvType.CLIENT)
   public static boolean canServerReceive(Identifier id) {
      return ClientPlayNetworking.canSend(id);
   }

   public static boolean canPlayerReceive(ServerPlayer player, Identifier id) {
      return ServerPlayNetworking.canSend(player, id);
   }

   public static <T extends CustomPacketPayload> void sendToServer(T payload) {
      ClientPacketListener connection = Minecraft.getInstance().getConnection();
      if (connection != null) {
         NetworkManager.collectPackets(PacketSink.client(), NetworkManager.c2s(), payload, connection.registryAccess());
      }
   }

   public static Packet<ClientGamePacketListener> createAddEntityPacket(Entity entity, ServerEntity serverEntity) {
      return SpawnEntityPacket.create(entity, serverEntity);
   }
}
