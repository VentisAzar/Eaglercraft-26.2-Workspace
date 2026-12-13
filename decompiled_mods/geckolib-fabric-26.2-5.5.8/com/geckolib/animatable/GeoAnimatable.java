package com.geckolib.animatable;

import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;

public interface GeoAnimatable {
   void registerControllers(AnimatableManager.ControllerRegistrar var1);

   AnimatableInstanceCache getAnimatableInstanceCache();

   @OverrideOnly
   @Nullable
   default AnimatableInstanceCache animatableCacheOverride() {
      return null;
   }
}
