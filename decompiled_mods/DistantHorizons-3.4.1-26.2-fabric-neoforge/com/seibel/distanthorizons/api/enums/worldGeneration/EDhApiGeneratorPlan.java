package com.seibel.distanthorizons.api.enums.worldGeneration;

public enum EDhApiGeneratorPlan {
   SURFACE_THEN_CHUNKS(true, true, true),
   SURFACE_ONLY(true, false, true),
   CHUNKS_ONLY(true, true, false),
   DISABLED(false, false, false);

   public final boolean generationEnabled;
   public final boolean chunkGenEnabled;
   public final boolean surfaceGenEnabled;

   EDhApiGeneratorPlan(boolean genEnabled, boolean chunkGenEnabled, boolean surfaceGenEnabled) {
      this.generationEnabled = genEnabled;
      this.chunkGenEnabled = chunkGenEnabled;
      this.surfaceGenEnabled = surfaceGenEnabled;
   }
}
