package com.anthonyhilyard.iceberg.fabric.services;

import com.anthonyhilyard.iceberg.services.IPlatformHelper;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

public class FabricPlatformHelper implements IPlatformHelper {
   private List<String> cachedModList = null;

   @Override
   public String getPlatformName() {
      return "Fabric";
   }

   @Override
   public boolean isModLoaded(String modId) {
      return FabricLoader.getInstance().isModLoaded(modId);
   }

   @Override
   public List<String> getAllModIds() {
      if (this.cachedModList == null) {
         this.cachedModList = FabricLoader.getInstance().getAllMods().stream().map(mod -> mod.getMetadata().getId()).toList();
      }

      return this.cachedModList;
   }

   @Override
   public boolean modVersionMeets(String modId, String versionString) {
      if (!versionString.contains("<") && !versionString.contains(">") && !versionString.contains("=") && !versionString.contains("~")) {
         boolean result = false;
         if (this.isModLoaded(modId)) {
            try {
               result = VersionPredicate.parse(">=" + versionString)
                  .test(((ModContainer)FabricLoader.getInstance().getModContainer(modId).get()).getMetadata().getVersion());
            } catch (Exception var5) {
            }
         }

         return result;
      } else {
         return false;
      }
   }
}
