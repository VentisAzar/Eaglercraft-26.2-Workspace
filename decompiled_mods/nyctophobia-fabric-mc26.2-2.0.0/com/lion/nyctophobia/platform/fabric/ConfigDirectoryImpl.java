package com.lion.nyctophobia.platform.fabric;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public class ConfigDirectoryImpl {
   public static Path getConfigDirectory() {
      return FabricLoader.getInstance().getConfigDir();
   }
}
