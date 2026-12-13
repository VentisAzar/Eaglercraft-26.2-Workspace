package ru.vidtu.ksyxis.platform;

import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.launch.MixinBootstrap;

public final class KFabric implements ModInitializer {
   public void onInitialize() {
      Logger logger = LogManager.getLogger("Ksyxis/KFabric");
      logger.info("Ksyxis: Ready to remove unneeded chunks. (platform: fabric, version: 1.4.6, mixin: {})", new Object[]{MixinBootstrap.VERSION});
   }

   @Override
   public String toString() {
      return "Ksyxis/KFabric{}";
   }
}
