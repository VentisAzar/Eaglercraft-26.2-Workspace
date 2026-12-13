package team.creative.ambientsounds;

import team.creative.ambientsounds.engine.AmbientEngine;
import team.creative.creativecore.Side;
import team.creative.creativecore.common.config.api.CreativeConfig;
import team.creative.creativecore.common.config.api.ICreativeConfig;
import team.creative.creativecore.common.config.api.CreativeConfig.DecimalRange;
import team.creative.creativecore.common.config.premade.SelectableConfig;

public class AmbientSoundsConfig implements ICreativeConfig {
   @CreativeConfig
   public SelectableConfig<String> engines = new SelectableConfig(0, new String[]{"basic"});
   @CreativeConfig
   @DecimalRange(min = 0.0, max = 1.0)
   public double volume = 1.0;
   @CreativeConfig
   public boolean useSoundMasterSource = false;
   @CreativeConfig
   public int scanStepAmount = 100;
   @CreativeConfig
   public boolean playSoundWithOffset = true;

   public void configured(Side side) {
      if (AmbientEngine.hasLoadedAtLeastOnce() && AmbientEngine.hasEngineChanged((String)this.engines.get())) {
         AmbientSounds.scheduleReload();
      }
   }
}
