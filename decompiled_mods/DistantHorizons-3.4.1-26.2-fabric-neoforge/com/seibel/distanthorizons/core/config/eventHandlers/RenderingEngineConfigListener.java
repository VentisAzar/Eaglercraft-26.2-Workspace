package com.seibel.distanthorizons.core.config.eventHandlers;

import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiRenderingEngine;
import com.seibel.distanthorizons.core.config.listeners.IConfigListener;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.render.RenderThreadTaskHandler;
import com.seibel.distanthorizons.core.wrapperInterfaces.IVersionConstants;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftRenderWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IDependencySetup;

public class RenderingEngineConfigListener implements IConfigListener, ConfigEntry.IShowEnumOptionFunc<EDhApiRenderingEngine> {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final IDependencySetup DEPENDENCY_SETUP = SingletonInjector.INSTANCE.get(IDependencySetup.class);
   private static final IMinecraftRenderWrapper MC_RENDER = SingletonInjector.INSTANCE.get(IMinecraftRenderWrapper.class);
   public static final RenderingEngineConfigListener INSTANCE = new RenderingEngineConfigListener();

   private RenderingEngineConfigListener() {
   }

   @Override
   public void onConfigValueSet() {
      RenderThreadTaskHandler.INSTANCE.queueRunningOnRenderThread("Config Render Engine Change", () -> {
         try {
            DEPENDENCY_SETUP.setRenderingApiBindingsFromConfigAsync();
         } catch (Exception e) {
            LOGGER.warn(e.getMessage(), e);
         }
      });
   }

   public boolean shouldShowEnum(EDhApiRenderingEngine enumValue) {
      EDhApiRenderingApi renderApi = MC_RENDER.getMcRenderingApi();
      if (renderApi == EDhApiRenderingApi.VULKAN && enumValue == EDhApiRenderingEngine.OPEN_GL) {
         return false;
      }

      IVersionConstants versionConstants = SingletonInjector.INSTANCE.get(IVersionConstants.class);
      return enumValue != EDhApiRenderingEngine.OPEN_GL || versionConstants == null || versionConstants.getOpenGlRenderingEngineSupported();
   }
}
