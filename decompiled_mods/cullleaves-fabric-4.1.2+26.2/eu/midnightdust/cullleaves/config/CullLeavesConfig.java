package eu.midnightdust.cullleaves.config;

import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.config.MidnightConfig.Entry;
import net.minecraft.client.Minecraft;

public class CullLeavesConfig extends MidnightConfig {
   @Entry
   public static boolean enabled = true;
   @Entry
   public static boolean cullRoots = true;

   public void writeChanges() {
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.level != null) {
         client.levelExtractor.allChanged();
      }

      super.writeChanges();
   }
}
