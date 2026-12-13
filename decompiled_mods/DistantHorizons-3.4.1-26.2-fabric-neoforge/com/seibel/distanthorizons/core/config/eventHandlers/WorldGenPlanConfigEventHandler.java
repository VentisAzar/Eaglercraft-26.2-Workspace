package com.seibel.distanthorizons.core.config.eventHandlers;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.config.listeners.IConfigListener;
import com.seibel.distanthorizons.core.config.types.ConfigEntry;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.wrapperInterfaces.minecraft.IMinecraftSharedWrapper;

public class WorldGenPlanConfigEventHandler implements IConfigListener, ConfigEntry.IShowEnumOptionFunc<EDhApiGeneratorPlan> {
   public static WorldGenPlanConfigEventHandler INSTANCE = new WorldGenPlanConfigEventHandler();
   public static IMinecraftSharedWrapper MC_SHARED = SingletonInjector.INSTANCE.get(IMinecraftSharedWrapper.class);

   private WorldGenPlanConfigEventHandler() {
   }

   @Override
   public void onConfigValueSet() {
      boolean supportsSurfaceGen = MC_SHARED.supportsSurfaceGeneration();
      if (!supportsSurfaceGen) {
         EDhApiGeneratorPlan genPlan = Config.Common.WorldGenerator.generatorPlan.get();
         if (genPlan.surfaceGenEnabled) {
            Config.Common.WorldGenerator.generatorPlan.set(EDhApiGeneratorPlan.CHUNKS_ONLY);
         }
      }
   }

   @Override
   public void onUiModify() {
   }

   public boolean shouldShowEnum(EDhApiGeneratorPlan genPlan) {
      boolean supportsSurfaceGen = MC_SHARED.supportsSurfaceGeneration();
      return supportsSurfaceGen ? true : !genPlan.surfaceGenEnabled;
   }
}
