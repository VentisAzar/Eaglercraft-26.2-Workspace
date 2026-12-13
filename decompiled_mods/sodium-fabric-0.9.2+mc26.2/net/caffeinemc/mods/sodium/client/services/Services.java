package net.caffeinemc.mods.sodium.client.services;

import java.util.ServiceLoader;
import java.util.ServiceLoader.Provider;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Services {
   private static final Logger LOGGER = LoggerFactory.getLogger("Sodium (Service)");

   public static <T> T load(Class<T> clazz) {
      T loadedService = ServiceLoader.load(clazz).findFirst().orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
      LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
      return loadedService;
   }

   public static <T> T loadOr(Class<T> clazz, Supplier<T> supplier) {
      T loadedService = ServiceLoader.load(clazz).findFirst().orElse(supplier.get());
      LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
      return loadedService;
   }

   public static <T extends ServiceProvider<U>, U> U loadConditionalOr(Class<T> clazz, Supplier<U> supplier) {
      U loadedService = (U)ServiceLoader.load(clazz)
         .stream()
         .map(Provider::get)
         .filter(ServiceProvider::isEnabled)
         .map(ServiceProvider::get)
         .findFirst()
         .orElseGet(supplier);
      LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
      return loadedService;
   }
}
