package com.geckolib;

import com.geckolib.service.GeckoLibEvents;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class GeckoLibClientServices {
   public static final GeckoLibEvents EVENTS = load(GeckoLibEvents.class);
   public static final com.geckolib.service.GeckoLibClient ITEM_RENDERING = load(com.geckolib.service.GeckoLibClient.class);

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
