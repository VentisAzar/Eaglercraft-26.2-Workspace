package com.lion.nyctophobia.platform;

import com.lion.nyctophobia.platform.fabric.ConfigDirectoryImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.nio.file.Path;

public class ConfigDirectory {
   @ExpectPlatform
   @Transformed
   public static Path getConfigDirectory() {
      return ConfigDirectoryImpl.getConfigDirectory();
   }
}
