package com.geckolib.network;

import com.geckolib.GeckoLibClient;
import com.geckolib.GeckoLibServices;
import com.geckolib.network.packet.MultiloaderPacket;
import com.geckolib.service.GeckoLibNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class GeckoLibNetworkingFabric implements GeckoLibNetworking {
   @Override
   public <B extends FriendlyByteBuf, P extends MultiloaderPacket> void registerPacketInternal(
      Type<P> payloadType, StreamCodec<B, P> codec, boolean isClientBound
   ) {
      if (isClientBound) {
         PayloadTypeRegistry.clientboundPlay().register(payloadType, codec);
         if (GeckoLibServices.PLATFORM.isPhysicalClient()) {
            GeckoLibClient.registerPacket(payloadType);
         }
      } else {
         PayloadTypeRegistry.serverboundPlay().register(payloadType, codec);
         ServerPlayNetworking.registerGlobalReceiver(
            payloadType, (packet, context) -> packet.receiveMessage(context.player(), context.player().level().getServer()::execute)
         );
      }
   }

   @Override
   public void sendToAllPlayersTrackingEntity(MultiloaderPacket packet, Entity trackingEntity) {
      if (trackingEntity instanceof ServerPlayer pl) {
         this.sendToPlayer(packet, pl);
      }

      for (ServerPlayer player : PlayerLookup.tracking(trackingEntity)) {
         this.sendToPlayer(packet, player);
      }
   }

   @Override
   public void sendToAllPlayersTrackingBlock(MultiloaderPacket packet, ServerLevel level, BlockPos pos) {
      for (ServerPlayer player : PlayerLookup.tracking(level, pos)) {
         this.sendToPlayer(packet, player);
      }
   }

   @Override
   public void sendToPlayer(MultiloaderPacket packet, ServerPlayer player) {
      ServerPlayNetworking.send(player, packet);
   }
}
