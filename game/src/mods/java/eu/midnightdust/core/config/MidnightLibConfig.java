package eu.midnightdust.core.config;

import eu.midnightdust.lib.config.MidnightConfig;
import eu.midnightdust.lib.util.PlatformFunctions;

public class MidnightLibConfig extends MidnightConfig {
   public static final boolean HAS_MODMENU = PlatformFunctions.isModLoaded("modmenu") || "neoforge".equals(PlatformFunctions.getPlatformName());
   @MidnightConfig.Entry
   public static MidnightLibConfig.ConfigButton config_screen_list = HAS_MODMENU ? MidnightLibConfig.ConfigButton.MODMENU : MidnightLibConfig.ConfigButton.TRUE;

   public static boolean shouldShowButton() {
      return config_screen_list.equals(MidnightLibConfig.ConfigButton.TRUE)
         || config_screen_list.equals(MidnightLibConfig.ConfigButton.MODMENU) && !HAS_MODMENU;
   }

   public enum ConfigButton {
      TRUE,
      FALSE,
      MODMENU;
   }
}
