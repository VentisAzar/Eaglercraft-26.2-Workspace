package com.geckolib.animatable;

import com.geckolib.GeckoLibServices;
import com.geckolib.animatable.client.GeoRenderProvider;
import com.geckolib.animatable.manager.AnimatableManager;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

public interface GeoReplacedEntity extends SingletonGeoAnimatable {
   @NonExtendable
   default void triggerAnim(Entity relatedEntity, @Nullable String controllerName, String animName) {
      if (relatedEntity.level().isClientSide()) {
         AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(relatedEntity.getId());
         if (controllerName != null) {
            animatableManager.tryTriggerAnimation(controllerName, animName);
         } else {
            animatableManager.tryTriggerAnimation(animName);
         }
      } else {
         GeckoLibServices.NETWORK.triggerEntityAnim(relatedEntity, true, controllerName, animName);
      }
   }

   @NonExtendable
   default void stopTriggeredAnim(Entity relatedEntity, @Nullable String controllerName, @Nullable String animName) {
      if (relatedEntity.level().isClientSide()) {
         AnimatableManager<GeoAnimatable> animatableManager = this.getAnimatableInstanceCache().getManagerForId(relatedEntity.getId());
         if (controllerName != null) {
            animatableManager.stopTriggeredAnimation(controllerName, animName);
         } else {
            animatableManager.stopTriggeredAnimation(animName);
         }
      } else {
         GeckoLibServices.NETWORK.stopTriggeredEntityAnim(relatedEntity, true, controllerName, animName);
      }
   }

   @NonExtendable
   @Override
   default void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
   }

   @NonExtendable
   @Override
   default Object getRenderProvider() {
      return null;
   }
}
