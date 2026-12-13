package com.seibel.distanthorizons.core.config.eventHandlers;

import com.seibel.distanthorizons.api.enums.rendering.EDhApiRendererMode;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.listeners.ConfigChangeListener;

public class QuickRenderToggleConfigEventHandler {
   public static QuickRenderToggleConfigEventHandler INSTANCE = new QuickRenderToggleConfigEventHandler();
   private final ConfigChangeListener<Boolean> quickRenderChangeListener = new ConfigChangeListener<>(Config.Client.quickEnableRendering, config -> {
      if (config.apiIsOverriding()) {
         Boolean apiValue = config.getApiValue();
         if (apiValue == null) {
            apiValue = false;
         }

         EDhApiRendererMode newMode = apiValue ? EDhApiRendererMode.DEFAULT : EDhApiRendererMode.DISABLED;
         Config.Client.Advanced.Debugging.rendererMode.setApiValueWithoutFiringEvents(newMode, config.getApiUser());
      } else {
         EDhApiRendererMode newMode = config.get() ? EDhApiRendererMode.DEFAULT : EDhApiRendererMode.DISABLED;
         Config.Client.Advanced.Debugging.rendererMode.setWithoutFiringEvents(newMode);
         Config.Client.Advanced.Debugging.rendererMode.setApiValueWithoutFiringEvents(null, null);
      }
   });
   private final ConfigChangeListener<EDhApiRendererMode> rendererModeChangeListener = new ConfigChangeListener<>(
      Config.Client.Advanced.Debugging.rendererMode, config -> {
         if (config.apiIsOverriding()) {
            EDhApiRendererMode apiValue = config.getApiValue();
            if (apiValue == null) {
               apiValue = EDhApiRendererMode.DEFAULT;
            }

            boolean newMode = apiValue == EDhApiRendererMode.DEFAULT;
            Config.Client.quickEnableRendering.setApiValueWithoutFiringEvents(newMode, config.getApiUser());
         } else {
            boolean newValue = Config.Client.Advanced.Debugging.rendererMode.get() != EDhApiRendererMode.DISABLED;
            Config.Client.quickEnableRendering.setWithoutFiringEvents(newValue);
            Config.Client.quickEnableRendering.setApiValueWithoutFiringEvents(null, null);
         }
      }
   );

   private QuickRenderToggleConfigEventHandler() {
   }

   public void setUiOnlyConfigValues() {
      boolean enableRendering = Config.Client.Advanced.Debugging.rendererMode.get() != EDhApiRendererMode.DISABLED;
      Config.Client.quickEnableRendering.set(enableRendering);
   }
}
