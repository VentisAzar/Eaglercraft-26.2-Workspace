package ca.fxco.moreculling.config;

import ca.fxco.moreculling.MoreCulling;
import ca.fxco.moreculling.utils.MathUtils;
import me.shedaniel.autoconfig.AutoConfig;

public class ConfigUpdater {
   public static void updateConfig(MoreCullingConfig config) {
      if (config.version == 0) {
         config.itemFrameLODRange = MathUtils.clamp((int)Math.round(Math.sqrt(config.itemFrameLODRange)), 0, 256);
         config.itemFrame3FaceCullingRange = MathUtils.clamp((float)Math.sqrt(config.itemFrame3FaceCullingRange), 2.0F, 16.0F);
      }

      if (config.version != MoreCulling.CURRENT_VERSION) {
         config.version = MoreCulling.CURRENT_VERSION;
         AutoConfig.getConfigHolder(MoreCullingConfig.class).save();
      }
   }
}
