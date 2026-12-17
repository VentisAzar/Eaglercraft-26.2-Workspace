package cc.cassian.mru.fabric;

import cc.cassian.mru.Platform;
import java.nio.file.Path;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

public class FabricPlatformImpl implements Platform {
   @Override
   public boolean isLoaded(String modid) {
      return FabricLoader.getInstance().isModLoaded(modid);
   }

   @Override
   public String loader() {
      return "fabric";
   }

   @Override
   public boolean isLoadingLoaded(String mod) {
      return this.isLoaded(mod);
   }

   @Override
   public Path configPath() {
      return FabricLoader.getInstance().getConfigDir();
   }

   @Override
   public ArrayList<String> getMods() {
      ArrayList<String> modContainers = new ArrayList<>();
      FabricLoader.getInstance().getAllMods().forEach(mod -> modContainers.add(mod.getMetadata().getId()));
      return modContainers;
   }

   @Override
   public boolean isDeveloperEnvironment() {
      return FabricLoader.getInstance().isDevelopmentEnvironment();
   }

   @Override
   public boolean isClient() {
      return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
   }
}
