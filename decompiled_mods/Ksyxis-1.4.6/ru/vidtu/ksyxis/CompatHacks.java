package ru.vidtu.ksyxis;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.embeddedt.modernfix.core.ModernFixMixinPlugin;

public final class CompatHacks {
   public static final int REPORT_CHUNKS;

   private CompatHacks() {
   }

   static {
      Logger logger = LogManager.getLogger("Ksyxis/KCompat");

      int chunks;
      try {
         boolean removeSpawnChunks = ModernFixMixinPlugin.instance.isOptionEnabled("perf.remove_spawn_chunks.MinecraftServer");
         logger.info("Ksyxis: Enabled compatibility hack with ModernFix. (removeSpawnChunks: {})", new Object[]{removeSpawnChunks});
         chunks = removeSpawnChunks ? 441 : 0;
      } catch (Throwable t) {
         logger.info("Ksyxis: No compatibility hacks were used.");
         chunks = 0;
      }

      REPORT_CHUNKS = chunks;
   }
}
