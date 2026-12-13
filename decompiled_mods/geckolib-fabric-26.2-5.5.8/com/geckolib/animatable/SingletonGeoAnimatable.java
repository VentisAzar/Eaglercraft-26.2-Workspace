package com.geckolib.animatable;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.cache.SyncedSingletonAnimatableCache;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public interface SingletonGeoAnimatable extends GeoAnimatable {
   static void registerSyncedAnimatable(SingletonGeoAnimatable animatable) {
      SyncedSingletonAnimatableCache.registerSyncedAnimatable(animatable);
   }

   @NonExtendable
   default void triggerAnim(Entity relatedEntity, long instanceId, @Nullable String controllerName, String animName) {
      if (relatedEntity.level().isClientSide()) {
         AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(instanceId);
         if (controllerName != null) {
            animatableManager.tryTriggerAnimation(controllerName, animName);
         } else {
            animatableManager.tryTriggerAnimation(animName);
         }
      } else {
         GeckoLibServices.NETWORK.triggerSingletonAnim(this, relatedEntity, instanceId, controllerName, animName);
      }
   }

   @NonExtendable
   default void stopTriggeredAnim(Entity relatedEntity, long instanceId, @Nullable String controllerName, @Nullable String animName) {
      if (relatedEntity.level().isClientSide()) {
         AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(instanceId);
         if (controllerName != null) {
            animatableManager.stopTriggeredAnimation(controllerName, animName);
         } else {
            animatableManager.stopTriggeredAnimation(animName);
         }
      } else {
         GeckoLibServices.NETWORK.stopTriggeredSingletonAnim(this, relatedEntity, instanceId, controllerName, animName);
      }
   }

   @NonExtendable
   default void triggerArmorAnim(Entity relatedEntity, long instanceId, @Nullable String controllerName, String animName) {
      this.triggerAnim(relatedEntity, -instanceId, controllerName, animName);
   }

   @NonExtendable
   default void stopTriggeredArmorAnim(Entity relatedEntity, long instanceId, @Nullable String controllerName, @Nullable String animName) {
      this.stopTriggeredAnim(relatedEntity, -instanceId, controllerName, animName);
   }

   @Override
   default @Nullable AnimatableInstanceCache animatableCacheOverride() {
      return new SingletonAnimatableInstanceCache(this);
   }

   default void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
   }

   default Object getRenderProvider() {
      return this.getAnimatableInstanceCache().getRenderProvider();
   }
}
