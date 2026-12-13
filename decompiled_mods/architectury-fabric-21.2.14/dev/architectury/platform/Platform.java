package dev.architectury.platform;

import architectury_inject_architectury_common_cecd9214d9804614820b410d62daee29_ce66472b30c2c2c75250d5ef438986956d6385c27ad6efbbb121fba21d4e4ef4architecturycommon21214devjar.PlatformMethods;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import dev.architectury.platform.fabric.PlatformImpl;
import dev.architectury.utils.Env;
import java.nio.file.Path;
import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.minecraft.SharedConstants;

public final class Platform {
   private static int simpleLoaderCache = -1;

   private Platform() {
   }

   public static boolean isFabric() {
      updateLoaderCache();
      return simpleLoaderCache == 0;
   }

   public static boolean isNeoForge() {
      updateLoaderCache();
      return simpleLoaderCache == 2;
   }

   private static void updateLoaderCache() {
      if (simpleLoaderCache == -1) {
         switch (PlatformMethods.getCurrentTarget()) {
            case "fabric":
               simpleLoaderCache = 0;
               break;
            case "forge":
               simpleLoaderCache = 1;
               break;
            case "neoforge":
               simpleLoaderCache = 2;
         }
      }
   }

   public static String getMinecraftVersion() {
      return SharedConstants.getCurrentVersion().id();
   }

   @ExpectPlatform
   @Transformed
   public static Path getGameFolder() {
      return PlatformImpl.getGameFolder();
   }

   @ExpectPlatform
   @Transformed
   public static Path getConfigFolder() {
      return PlatformImpl.getConfigFolder();
   }

   @ExpectPlatform
   @Transformed
   public static Path getModsFolder() {
      return PlatformImpl.getModsFolder();
   }

   @ExpectPlatform
   @Transformed
   public static Env getEnvironment() {
      return PlatformImpl.getEnvironment();
   }

   @ExpectPlatform
   @Transformed
   public static EnvType getEnv() {
      return PlatformImpl.getEnv();
   }

   @ExpectPlatform
   @Transformed
   public static boolean isModLoaded(String id) {
      return PlatformImpl.isModLoaded(id);
   }

   @ExpectPlatform
   @Transformed
   public static Mod getMod(String id) {
      return PlatformImpl.getMod(id);
   }

   public static Optional<Mod> getOptionalMod(String id) {
      try {
         return Optional.of(getMod(id));
      } catch (NoSuchElementException e) {
         return Optional.empty();
      }
   }

   @ExpectPlatform
   @Transformed
   public static Collection<Mod> getMods() {
      return PlatformImpl.getMods();
   }

   @ExpectPlatform
   @Transformed
   public static Collection<String> getModIds() {
      return PlatformImpl.getModIds();
   }

   @ExpectPlatform
   @Transformed
   public static boolean isDevelopmentEnvironment() {
      return PlatformImpl.isDevelopmentEnvironment();
   }
}
