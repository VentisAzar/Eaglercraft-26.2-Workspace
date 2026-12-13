package com.geckolib.animatable;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.manager.AnimatableManager;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public interface GeoEntity extends GeoAnimatable {
   @NonExtendable
   default void triggerAnim(@Nullable String controllerName, String animName) {
      Entity entity = (Entity)this;
      if (entity.level().isClientSide()) {
         AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(entity.getId());
         if (controllerName != null) {
            animatableManager.tryTriggerAnimation(controllerName, animName);
         } else {
            animatableManager.tryTriggerAnimation(animName);
         }
      } else {
         GeckoLibServices.NETWORK.triggerEntityAnim(entity, false, controllerName, animName);
      }
   }

   @NonExtendable
   default void stopTriggeredAnim(@Nullable String controllerName, @Nullable String animName) {
      Entity entity = (Entity)this;
      if (entity.level().isClientSide()) {
         AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(entity.getId());
         if (controllerName != null) {
            animatableManager.stopTriggeredAnimation(controllerName, animName);
         } else {
            animatableManager.stopTriggeredAnimation(animName);
         }
      } else {
         GeckoLibServices.NETWORK.stopTriggeredEntityAnim(entity, false, controllerName, animName);
      }
   }
}
