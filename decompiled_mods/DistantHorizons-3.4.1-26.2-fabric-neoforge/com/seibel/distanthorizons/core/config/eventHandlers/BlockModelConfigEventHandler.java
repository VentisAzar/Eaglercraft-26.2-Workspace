package com.seibel.distanthorizons.core.config.eventHandlers;

import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.listeners.IConfigListener;

public class BlockModelConfigEventHandler implements IConfigListener {
   public static BlockModelConfigEventHandler INSTANCE = new BlockModelConfigEventHandler();

   private BlockModelConfigEventHandler() {
   }

   @Override
   public void onConfigValueSet() {
   }

   @Override
   public void onUiModify() {
      boolean modelsEnabled = Config.Client.Advanced.Graphics.Model.enableBlockModels.get();
      Config.Client.Advanced.Graphics.Model.enableNonCollidingBlockModels.setWithoutSaving(modelsEnabled);
   }
}
