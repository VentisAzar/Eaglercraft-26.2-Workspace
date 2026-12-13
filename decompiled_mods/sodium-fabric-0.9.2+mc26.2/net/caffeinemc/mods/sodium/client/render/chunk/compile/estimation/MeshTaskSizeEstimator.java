package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import java.util.EnumMap;
import java.util.Map;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.minecraft.client.multiplayer.ClientLevel;

public class MeshTaskSizeEstimator extends Average1DEstimator<MeshResultSize.SectionCategory> {
   public static final float NEW_DATA_RATIO = 0.02F;
   private final int seaLevelChunk;

   public MeshTaskSizeEstimator(ClientLevel level) {
      super(0.02F, RenderRegion.SECTION_BUFFER_ESTIMATE);
      this.seaLevelChunk = level.getSeaLevel() >> 4;
   }

   public long estimateSize(RenderSection section) {
      long lastResultSize = section.getLastMeshResultSize();
      return lastResultSize != MeshResultSize.NO_DATA ? lastResultSize : this.predict(MeshResultSize.SectionCategory.forSection(section, this.seaLevelChunk));
   }

   public MeshResultSize resultForSection(RenderSection section, long resultSize) {
      return new MeshResultSize(MeshResultSize.SectionCategory.forSection(section, this.seaLevelChunk), resultSize);
   }

   @Override
   protected <T> Map<MeshResultSize.SectionCategory, T> createMap() {
      return new EnumMap<>(MeshResultSize.SectionCategory.class);
   }
}
