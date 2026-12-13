package ru.vidtu.ksyxis.platform;

import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

public final class KCore implements IFMLLoadingPlugin {
   public String getAccessTransformerClass() {
      return null;
   }

   public String[] getASMTransformerClass() {
      return null;
   }

   public String getModContainerClass() {
      return null;
   }

   public String getSetupClass() {
      return null;
   }

   public void injectData(Map<String, Object> data) {
      Logger logger = LogManager.getLogger("Ksyxis/KCore");

      try {
         logger.info("Ksyxis: Performing manual Mixin bootstrap... (version: 1.4.6, mixin: {})", new Object[]{MixinBootstrap.VERSION});
         MixinBootstrap.init();
         Mixins.addConfiguration("ksyxis.mixins.json");
         logger.info("Ksyxis: Manual Mixin bootstrap done.");
      } catch (Throwable t) {
         if (t.getClass() == NoClassDefFoundError.class && "org/spongepowered/asm/launch/MixinBootstrap".equals(t.getMessage())) {
            throw new RuntimeException("Ksyxis: No Mixin found. (data: " + data + ')', t);
         } else {
            throw new RuntimeException("Ksyxis: Unexpected core error. (data: " + data + ')', t);
         }
      }
   }

   @Override
   public String toString() {
      return "Ksyxis/KCore{}";
   }
}
