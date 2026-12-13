package com.geckolib;

import com.geckolib.service.GeckoLibNetworking;
import com.geckolib.service.GeckoLibPlatform;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public final class GeckoLibServices {
   public static final GeckoLibPlatform PLATFORM = load(GeckoLibPlatform.class);
   public static final GeckoLibNetworking NETWORK = load(GeckoLibNetworking.class);

   private static <T> T load(Class<T> clazz) {
      return load(clazz, null);
   }

   private static <T> T load(Class<T> clazz, @Nullable Supplier<T> defaultInstance) {
      T loadedService = ServiceLoader.load(clazz)
         .findFirst()
         .or(defaultInstance == null ? Optional::empty : () -> Optional.of(defaultInstance.get()))
         .orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
      GeckoLibConstants.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
      return loadedService;
   }
}
