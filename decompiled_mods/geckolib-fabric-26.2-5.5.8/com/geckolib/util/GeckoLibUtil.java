package com.geckolib.util;

import com.geckolib.GeckoLibConstants;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.instance.InstancedAnimatableInstanceCache;
import com.geckolib.animatable.instance.SingletonAnimatableInstanceCache;
import com.geckolib.animation.object.EasingType;
import com.geckolib.animation.object.LoopType;
import com.geckolib.cache.GeckoLibResources;
import com.geckolib.loading.loader.GeckoLibLoader;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import java.util.Objects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class GeckoLibUtil {
   public static AnimatableInstanceCache createInstanceCache(GeoAnimatable animatable) {
      AnimatableInstanceCache cache = animatable.animatableCacheOverride();
      return cache != null ? cache : createInstanceCache(animatable, !(animatable instanceof Entity) && !(animatable instanceof BlockEntity));
   }

   public static AnimatableInstanceCache createInstanceCache(GeoAnimatable animatable, boolean singletonObject) {
      AnimatableInstanceCache cache = animatable.animatableCacheOverride();
      if (cache != null) {
         return cache;
      } else {
         return singletonObject ? new SingletonAnimatableInstanceCache(animatable) : new InstancedAnimatableInstanceCache(animatable);
      }
   }

   public static synchronized LoopType addCustomLoopType(String name, LoopType loopType) {
      return LoopType.register(name, loopType);
   }

   public static synchronized EasingType addCustomEasingType(String name, EasingType easingType) {
      return EasingType.register(name, easingType);
   }

   public static synchronized EasingType addCustomSimpleEasingType(String name, Double2DoubleFunction function) {
      return EasingType.registerSimple(name, function);
   }

   public static synchronized void addResourceLoader(GeckoLibLoader.Predicate predicate, GeckoLibLoader<?> loader) {
      GeckoLibResources.addLoader(predicate, loader);
   }

   @Internal
   public static boolean areComponentsMatchingIgnoringGeckoLibId(PatchedDataComponentMap map1, PatchedDataComponentMap map2) {
      DataComponentType<Long> stackId = GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get();
      boolean patched = false;
      if (map1.has(stackId)) {
         PatchedDataComponentMap prevMap = map1;
         boolean copyOnWrite = prevMap.copyOnWrite;
         (map1 = map1.copy()).remove(stackId);
         map1.copyOnWrite = copyOnWrite;
         patched = true;
      }

      if (map2.has(stackId)) {
         PatchedDataComponentMap prevMap = map2;
         boolean copyOnWrite = prevMap.copyOnWrite;
         (map2 = map2.copy()).remove(stackId);
         map2.copyOnWrite = copyOnWrite;
         patched = true;
      }

      return patched && Objects.equals(map1, map2);
   }

   private GeckoLibUtil() {
   }
}
