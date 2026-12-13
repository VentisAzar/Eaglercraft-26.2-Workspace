package com.seibel.distanthorizons.common.wrappers.worldGeneration.step;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.DhChunkGenerator;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.DhLitWorldGenRegion;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.ThreadWorldGenParams;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.gridList.ArrayGridList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;

public final class StepFeatures extends AbstractWorldGenStep {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   public static final ChunkStatus STATUS = ChunkStatus.FEATURES;
   private final DhChunkGenerator dhChunkGen;
   public static final Set<String> LOGGED_ERRORS = Collections.newSetFromMap(new ConcurrentHashMap<>());

   public StepFeatures(DhChunkGenerator dhChunkGen) {
      this.dhChunkGen = dhChunkGen;
   }

   @Override
   public ChunkStatus getChunkStatus() {
      return STATUS;
   }

   @Override
   public void generateGroup(ThreadWorldGenParams tParams, DhLitWorldGenRegion worldGenRegion, ArrayGridList<ChunkWrapper> chunkWrappers) {
      for (ChunkWrapper chunkWrapper : this.getChunkWrappersToGenerate(chunkWrappers)) {
         ChunkAccess chunk = chunkWrapper.getChunk();

         try {
            if (worldGenRegion.hasChunk(chunkWrapper.getChunkPos().getX(), chunkWrapper.getChunkPos().getZ())) {
               this.dhChunkGen.globalParams.generator.applyBiomeDecoration(worldGenRegion, chunk, tParams.structFeatManager.forWorldGenRegion(worldGenRegion));
            } else {
               LOGGER.warn("Unable to generate features for chunk at pos [" + chunkWrapper.getChunkPos() + "], world gen region doesn't contain the chunk.");
            }

            Heightmap.primeHeightmaps(chunk, STATUS.heightmapsAfter());
         } catch (ConcurrentModificationException e) {
            String message = "Concurrency issue when generating features for chunk at pos ["
               + chunkWrapper.getChunkPos()
               + "], error: ["
               + e.getMessage()
               + "], this message will only be logged once. This issue cannot be resolved from DH's end.";
            if (LOGGED_ERRORS.add(e.getMessage())) {
               LOGGER.error(message, e);
            }
         } catch (Exception e) {
            String message = "Unexpected issue when generating features for chunk at pos ["
               + chunkWrapper.getChunkPos()
               + "], error: ["
               + e.getMessage()
               + "].";
            if (LOGGED_ERRORS.add(e.getMessage())) {
               LOGGER.error(message, e);
            }
         }
      }
   }
}
