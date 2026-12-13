package ca.fxco.moreculling.platform;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.platform.services.IPlatformHelper;
import java.util.ServiceLoader;

public class Services {
   public static final IPlatformHelper PLATFORM = load(IPlatformHelper.class);

   public static <T> T load(Class<T> clazz) {
      T loadedService = ServiceLoader.load(clazz).findFirst().orElseThrow(() -> new NullPointerException("Failed to load service for " + clazz.getName()));
      MoreCulling.LOGGER.debug("Loaded {} for service {}", loadedService, clazz);
      return loadedService;
   }
}
