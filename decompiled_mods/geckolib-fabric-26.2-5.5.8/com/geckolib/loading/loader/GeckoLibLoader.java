package com.geckolib.loading.loader;

import com.geckolib.cache.animation.BakedAnimations;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.loading.math.MathParser;
import java.util.function.BiPredicate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;

public interface GeckoLibLoader<T> {
   String[] supportedExtensions();

   T deserializeGeckoLibModelFile(Identifier var1, Resource var2) throws RuntimeException;

   T deserializeGeckoLibAnimationFile(Identifier var1, Resource var2) throws RuntimeException;

   BakedGeoModel bakeGeckoLibModelFile(Identifier var1, T var2) throws RuntimeException;

   BakedAnimations bakeGeckoLibAnimationsFile(Identifier var1, T var2, MathParser var3) throws RuntimeException;

   @FunctionalInterface
   interface Predicate extends BiPredicate<Identifier, Resource> {
      boolean shouldHandle(Identifier var1, Resource var2);

      @Deprecated
      default boolean test(Identifier identifier, Resource resource) {
         return this.shouldHandle(identifier, resource);
      }
   }
}
