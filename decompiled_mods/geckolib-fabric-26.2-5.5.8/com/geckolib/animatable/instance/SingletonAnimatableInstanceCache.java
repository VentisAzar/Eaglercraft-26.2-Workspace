package com.geckolib.animatable.instance;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.manager.AnimatableManager;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.time.Duration;
import java.util.concurrent.ExecutionException;
import org.jetbrains.annotations.ApiStatus.Internal;

public class SingletonAnimatableInstanceCache extends AnimatableInstanceCache {
   protected final LoadingCache<Long, AnimatableManager<?>> managers = CacheBuilder.newBuilder()
      .expireAfterAccess(Duration.ofMinutes(5L))
      .build(new CacheLoader<Long, AnimatableManager<?>>() {
         public AnimatableManager<?> load(Long key) {
            return SingletonAnimatableInstanceCache.this.createManagerForId(key);
         }
      });

   @Internal
   public SingletonAnimatableInstanceCache(GeoAnimatable animatable) {
      super(animatable);
   }

   @Override
   public <T extends GeoAnimatable> AnimatableManager<T> getManagerForId(long uniqueId) {
      try {
         return (AnimatableManager<T>)this.managers.get(uniqueId);
      } catch (ExecutionException ignored) {
         AnimatableManager<T> manager = this.createManagerForId(uniqueId);
         this.managers.put(uniqueId, manager);
         return manager;
      }
   }

   protected <T extends GeoAnimatable> AnimatableManager<T> createManagerForId(long uniqueId) {
      return new AnimatableManager<>(this.animatable);
   }
}
