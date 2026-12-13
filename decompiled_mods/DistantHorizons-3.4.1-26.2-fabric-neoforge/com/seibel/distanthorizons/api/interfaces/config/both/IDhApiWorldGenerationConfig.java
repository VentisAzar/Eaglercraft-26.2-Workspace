package com.seibel.distanthorizons.api.interfaces.config.both;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigGroup;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfigValue;

public interface IDhApiWorldGenerationConfig extends IDhApiConfigGroup {
   @Deprecated
   IDhApiConfigValue<Boolean> enableDistantWorldGeneration();

   IDhApiConfigValue<EDhApiGeneratorPlan> GeneratorPlan();

   @Deprecated
   default IDhApiConfigValue<EDhApiDistantGeneratorMode> distantGeneratorMode() {
      return this.chunkGeneratorMode();
   }

   IDhApiConfigValue<EDhApiDistantGeneratorMode> chunkGeneratorMode();
}
