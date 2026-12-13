package com.geckolib.service;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.cache.SyncedSingletonAnimatableCache;
import com.geckolib.network.packet.MultiloaderPacket;
import com.geckolib.network.packet.blockentity.BlockEntityAnimTriggerPacket;
import com.geckolib.network.packet.blockentity.StatelessBlockEntityPlayAnimPacket;
import com.geckolib.network.packet.blockentity.StatelessBlockEntityStopAnimPacket;
import com.geckolib.network.packet.blockentity.StopTriggeredBlockEntityAnimPacket;
import com.geckolib.network.packet.entity.EntityAnimTriggerPacket;
import com.geckolib.network.packet.entity.StatelessEntityPlayAnimPacket;
import com.geckolib.network.packet.entity.StatelessEntityStopAnimPacket;
import com.geckolib.network.packet.entity.StopTriggeredEntityAnimPacket;
import com.geckolib.network.packet.singleton.SingletonAnimTriggerPacket;
import com.geckolib.network.packet.singleton.StatelessSingletonPlayAnimPacket;
import com.geckolib.network.packet.singleton.StatelessSingletonStopAnimPacket;
import com.geckolib.network.packet.singleton.StopTriggeredSingletonAnimPacket;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.Nullable;

public interface GeckoLibNetworking {
   static void init() {
      registerPacket(BlockEntityAnimTriggerPacket.TYPE, BlockEntityAnimTriggerPacket.CODEC, true);
      registerPacket(SingletonAnimTriggerPacket.TYPE, SingletonAnimTriggerPacket.CODEC, true);
      registerPacket(EntityAnimTriggerPacket.TYPE, EntityAnimTriggerPacket.CODEC, true);
      registerPacket(StopTriggeredBlockEntityAnimPacket.TYPE, StopTriggeredBlockEntityAnimPacket.CODEC, true);
      registerPacket(StopTriggeredEntityAnimPacket.TYPE, StopTriggeredEntityAnimPacket.CODEC, true);
      registerPacket(StopTriggeredSingletonAnimPacket.TYPE, StopTriggeredSingletonAnimPacket.CODEC, true);
      registerPacket(StatelessEntityPlayAnimPacket.TYPE, StatelessEntityPlayAnimPacket.CODEC, true);
      registerPacket(StatelessBlockEntityPlayAnimPacket.TYPE, StatelessBlockEntityPlayAnimPacket.CODEC, true);
      registerPacket(StatelessSingletonPlayAnimPacket.TYPE, StatelessSingletonPlayAnimPacket.CODEC, true);
      registerPacket(StatelessEntityStopAnimPacket.TYPE, StatelessEntityStopAnimPacket.CODEC, true);
      registerPacket(StatelessBlockEntityStopAnimPacket.TYPE, StatelessBlockEntityStopAnimPacket.CODEC, true);
      registerPacket(StatelessSingletonStopAnimPacket.TYPE, StatelessSingletonStopAnimPacket.CODEC, true);
   }

   @Internal
   private static <B extends FriendlyByteBuf, P extends MultiloaderPacket> void registerPacket(
      Type<P> payloadType, StreamCodec<B, P> codec, boolean isClientBound
   ) {
      GeckoLibServices.NETWORK.registerPacketInternal(payloadType, codec, isClientBound);
   }

   @Internal
   <B extends FriendlyByteBuf, P extends MultiloaderPacket> void registerPacketInternal(Type<P> var1, StreamCodec<B, P> var2, boolean var3);

   void sendToAllPlayersTrackingEntity(MultiloaderPacket var1, Entity var2);

   void sendToAllPlayersTrackingBlock(MultiloaderPacket var1, ServerLevel var2, BlockPos var3);

   void sendToPlayer(MultiloaderPacket var1, ServerPlayer var2);

   default void triggerBlockEntityAnim(BlockPos pos, ServerLevel level, @Nullable String controllerName, String animName) {
      this.sendToAllPlayersTrackingBlock(new BlockEntityAnimTriggerPacket(pos, Optional.ofNullable(controllerName), animName), level, pos);
   }

   default void triggerEntityAnim(Entity entity, boolean isReplacedEntity, @Nullable String controllerName, String animName) {
      this.sendToAllPlayersTrackingEntity(new EntityAnimTriggerPacket(entity.getId(), isReplacedEntity, Optional.ofNullable(controllerName), animName), entity);
   }

   default void triggerSingletonAnim(SingletonGeoAnimatable animatable, Entity entityToTrack, long instanceId, @Nullable String controllerName, String animName) {
      this.sendToAllPlayersTrackingEntity(
         new SingletonAnimTriggerPacket(SyncedSingletonAnimatableCache.getOrCreateId(animatable), instanceId, Optional.ofNullable(controllerName), animName),
         entityToTrack
      );
   }

   default void stopTriggeredBlockEntityAnim(BlockPos pos, ServerLevel level, @Nullable String controllerName, @Nullable String animName) {
      this.sendToAllPlayersTrackingBlock(
         new StopTriggeredBlockEntityAnimPacket(pos, Optional.ofNullable(controllerName), Optional.ofNullable(animName)), level, pos
      );
   }

   default void stopTriggeredEntityAnim(Entity entity, boolean isReplacedEntity, @Nullable String controllerName, @Nullable String animName) {
      this.sendToAllPlayersTrackingEntity(
         new StopTriggeredEntityAnimPacket(entity.getId(), isReplacedEntity, Optional.ofNullable(controllerName), Optional.ofNullable(animName)), entity
      );
   }

   default void stopTriggeredSingletonAnim(
      SingletonGeoAnimatable animatable, Entity entityToTrack, long instanceId, @Nullable String controllerName, @Nullable String animName
   ) {
      this.sendToAllPlayersTrackingEntity(
         new StopTriggeredSingletonAnimPacket(
            SyncedSingletonAnimatableCache.getOrCreateId(animatable), instanceId, Optional.ofNullable(controllerName), Optional.ofNullable(animName)
         ),
         entityToTrack
      );
   }
}
