package com.geckolib.animatable.stateless;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.SingletonGeoAnimatable;
import com.geckolib.animation.RawAnimation;
import com.geckolib.cache.SyncedSingletonAnimatableCache;
import com.geckolib.network.packet.singleton.StatelessSingletonPlayAnimPacket;
import com.geckolib.network.packet.singleton.StatelessSingletonStopAnimPacket;
import net.minecraft.world.entity.Entity;

public non-sealed interface StatelessGeoSingletonAnimatable extends StatelessAnimatable, SingletonGeoAnimatable {
   default void playAnimation(String animation, Entity relatedEntity, long instanceId) {
      this.playAnimation(RawAnimation.begin().thenPlay(animation), relatedEntity, instanceId);
   }

   default void playLoopingAnimation(String animation, Entity relatedEntity, long instanceId) {
      this.playAnimation(RawAnimation.begin().thenLoop(animation), relatedEntity, instanceId);
   }

   default void playAndHoldAnimation(String animation, Entity relatedEntity, long instanceId) {
      this.playAnimation(RawAnimation.begin().thenPlayAndHold(animation), relatedEntity, instanceId);
   }

   default void stopAnimation(RawAnimation animation, Entity relatedEntity, long instanceId) {
      this.stopAnimation(
         animation.getStageCount() == 1 ? animation.getAnimationStages().getFirst().animationName() : animation.toString(), relatedEntity, instanceId
      );
   }

   default void playAnimation(RawAnimation animation, Entity relatedEntity, long instanceId) {
      if (relatedEntity.level().isClientSide()) {
         this.handleClientAnimationPlay(this, instanceId, animation);
      } else {
         GeckoLibServices.NETWORK
            .sendToAllPlayersTrackingEntity(
               new StatelessSingletonPlayAnimPacket(SyncedSingletonAnimatableCache.getOrCreateId(this), instanceId, animation), relatedEntity
            );
      }
   }

   default void stopAnimation(String animation, Entity relatedEntity, long instanceId) {
      if (relatedEntity.level().isClientSide()) {
         this.handleClientAnimationStop(this, instanceId, animation);
      } else {
         GeckoLibServices.NETWORK
            .sendToAllPlayersTrackingEntity(
               new StatelessSingletonStopAnimPacket(SyncedSingletonAnimatableCache.getOrCreateId(this), instanceId, animation), relatedEntity
            );
      }
   }

   @Deprecated
   @Override
   default void playAnimation(String animation) {
      throw new IllegalStateException("Cannot use non-level method handlers on StatelessSingletonGeoAnimatable");
   }

   @Deprecated
   @Override
   default void playLoopingAnimation(String animation) {
      throw new IllegalStateException("Cannot use non-level method handlers on StatelessSingletonGeoAnimatable");
   }

   @Deprecated
   @Override
   default void playAndHoldAnimation(String animation) {
      throw new IllegalStateException("Cannot use non-level method handlers on StatelessSingletonGeoAnimatable");
   }

   @Deprecated
   @Override
   default void stopAnimation(RawAnimation animation) {
      throw new IllegalStateException("Cannot use non-level method handlers on StatelessSingletonGeoAnimatable");
   }

   @Deprecated
   @Override
   default void playAnimation(RawAnimation animation) {
      throw new IllegalStateException("Cannot use non-level method handlers on StatelessSingletonGeoAnimatable");
   }

   @Deprecated
   @Override
   default void stopAnimation(String animation) {
      throw new IllegalStateException("Cannot use non-level method handlers on StatelessSingletonGeoAnimatable");
   }
}
