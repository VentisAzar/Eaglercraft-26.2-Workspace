package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;

public record MeshResultSize(MeshResultSize.SectionCategory category, long resultSize) implements Average1DEstimator.Value<MeshResultSize.SectionCategory> {
   public static long NO_DATA = -1L;

   @Override
   public long value() {
      return this.resultSize;
   }

   public enum SectionCategory {
      LOW,
      UNDERGROUND,
      WATER_LEVEL,
      SURFACE,
      HIGH;

      public static MeshResultSize.SectionCategory forSection(RenderSection section, int seaLevelChunk) {
         int sectionY = section.getChunkY();
         if (sectionY == seaLevelChunk) {
            return WATER_LEVEL;
         } else if (sectionY < seaLevelChunk - 4) {
            return LOW;
         } else if (sectionY < seaLevelChunk) {
            return UNDERGROUND;
         } else {
            return sectionY < seaLevelChunk + 3 ? SURFACE : HIGH;
         }
      }
   }
}
