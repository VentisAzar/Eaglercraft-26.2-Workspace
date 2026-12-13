package dev.imb11.mru;

import cc.cassian.mru.Platform;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class LoaderUtils {
   public static Path getConfigPath(String modID, String configFileName, String configExtension) {
      return Platform.INSTANCE.configPath().resolve(modID).resolve(configFileName + "." + configExtension);
   }

   public static boolean isModInstalled(String modid) {
      return Platform.INSTANCE.isLoaded(modid);
   }

   public static Path getGameDir() {
      return FabricLoader.getInstance().getGameDir();
   }

   public static Path getConfigFolder(String modID) {
      return Platform.INSTANCE.configPath();
   }

   public static boolean isDevelopmentEnvironment() {
      return Platform.INSTANCE.isDeveloperEnvironment();
   }
}
