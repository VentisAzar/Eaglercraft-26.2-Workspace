package com.seibel.distanthorizons.core.config.api.converters;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.coreapi.interfaces.config.IConverter;

public class ApiGeneratorModeToBoolConverter implements IConverter<EDhApiGeneratorPlan, Boolean> {
   public EDhApiGeneratorPlan convertToCoreType(Boolean genEnabled) {
      return genEnabled ? EDhApiGeneratorPlan.SURFACE_THEN_CHUNKS : EDhApiGeneratorPlan.DISABLED;
   }

   public Boolean convertToApiType(EDhApiGeneratorPlan genMode) {
      return genMode.generationEnabled;
   }
}
