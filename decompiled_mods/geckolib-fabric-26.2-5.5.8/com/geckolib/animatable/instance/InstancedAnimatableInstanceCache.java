package com.geckolib.animatable.instance;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.google.common.base.Supplier;
import com.google.common.base.Suppliers;

public class InstancedAnimatableInstanceCache extends AnimatableInstanceCache {
   protected final Supplier<AnimatableManager<?>> manager = Suppliers.memoize(() -> new AnimatableManager(this.animatable));

   public InstancedAnimatableInstanceCache(GeoAnimatable animatable) {
      super(animatable);
   }

   @Override
   public AnimatableManager<?> getManagerForId(long uniqueId) {
      return (AnimatableManager<?>)this.manager.get();
   }
}
