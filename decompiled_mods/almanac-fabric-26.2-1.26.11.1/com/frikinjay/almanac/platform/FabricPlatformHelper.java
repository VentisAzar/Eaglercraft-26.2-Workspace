package com.frikinjay.almanac.platform;

import com.frikinjay.almanac.platform.services.IPlatformHelper;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

public class FabricPlatformHelper implements IPlatformHelper {
   @Override
   public String getPlatformName() {
      return "Fabric";
   }

   @Override
   public boolean isModLoaded(String modId) {
      return FabricLoader.getInstance().isModLoaded(modId);
   }

   @Override
   public boolean isDevelopmentEnvironment() {
      return FabricLoader.getInstance().isDevelopmentEnvironment();
   }

   @Override
   public Path getConfigDirectory() {
      return FabricLoader.getInstance().getConfigDir();
   }

   @Override
   public Path getWorldDataDirectory(MinecraftServer server) {
      return server.getWorldPath(LevelResource.ROOT).resolve("data");
   }
}
