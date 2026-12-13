package ru.vidtu.ksyxis.platform;

import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;

@Mod("ksyxis")
public final class KNeoForge {
   public KNeoForge() {
      Logger logger = LogManager.getLogger("Ksyxis/KNeoForge");
      logger.info("Ksyxis: Ready to remove unneeded chunks. (platform: neoforge, version: 1.4.6, mixin: {})", new Object[]{MixinBootstrap.VERSION});
   }

   @Override
   public String toString() {
      return "Ksyxis/KNeoForge{}";
   }
}
