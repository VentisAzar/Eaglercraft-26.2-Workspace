package com.frikinjay.almanac.platform.services;

import java.nio.file.Path;
import net.minecraft.server.MinecraftServer;

public interface IPlatformHelper {
   String getPlatformName();

   boolean isModLoaded(String var1);

   boolean isDevelopmentEnvironment();

   default String getEnvironmentName() {
      return this.isDevelopmentEnvironment() ? "development" : "production";
   }

   Path getConfigDirectory();

   Path getWorldDataDirectory(MinecraftServer var1);
}
