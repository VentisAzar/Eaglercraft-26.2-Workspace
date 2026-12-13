package ru.vidtu.ksyxis.platform;

import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;

@Mod(value = "ksyxis", modid = "ksyxis", acceptableRemoteVersions = "*")
public final class KForge {
   public KForge() {
      Logger logger = LogManager.getLogger("Ksyxis/KForge");

      try {
         logger.info("Ksyxis: Ready to remove unneeded chunks. (platform: forge, version: 1.4.6, mixin: {})", new Object[]{MixinBootstrap.VERSION});
      } catch (NoClassDefFoundError ncdfe) {
         if ("org/spongepowered/asm/launch/MixinBootstrap".equals(ncdfe.getMessage())) {
            throw new RuntimeException("Ksyxis: No Mixin found.", ncdfe);
         } else {
            throw ncdfe;
         }
      }
   }

   @Override
   public String toString() {
      return "Ksyxis/KForge{}";
   }
}
