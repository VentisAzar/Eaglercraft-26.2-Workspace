package com.seibel.distanthorizons.core.util;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.file.fullDatafile.GeneratedFullDataSourceProvider;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos;

public class WorldGenUtil {
   public static boolean isPosInWorldGenRange(long requestedPos, int centerChunkX, int centerChunkZ, int maxChunkRadius) {
      if (maxChunkRadius <= 0) {
         return true;
      }

      DhBlockPos centerBlockPos = new DhChunkPos(centerChunkX, centerChunkZ).centerBlockPos();
      int blockDistanceFromCenter = DhSectionPos.getChebyshevSignedBlockDistance(requestedPos, centerBlockPos);
      int maxBlockRadius = maxChunkRadius * 16;
      return blockDistanceFromCenter <= maxBlockRadius;
   }

   public static int getMaxRegenDistanceInBlocks() {
      int lodChunkDist = Config.Client.Advanced.Graphics.Quality.lodChunkRenderDistanceRadius.get();
      int lodBlockDist = lodChunkDist * 16;
      double percent = Config.Common.WorldGenerator.surfaceRegenMaxDistancePercent.get();
      return percent < 0.0 ? -1 : (int)(lodBlockDist * percent);
   }

   public static boolean regenAllowed(FullDataSourceProviderV2 provider) {
      if (!(provider instanceof GeneratedFullDataSourceProvider)) {
         return false;
      } else {
         return !provider.getGeneratorPlan().chunkGenEnabled
            ? false
            : !Config.Common.WorldGenerator.generatorPlan.get().surfaceGenEnabled
               || Config.Common.WorldGenerator.chunkGeneratorMode.get() != EDhApiDistantGeneratorMode.PRE_EXISTING_ONLY;
      }
   }
}
