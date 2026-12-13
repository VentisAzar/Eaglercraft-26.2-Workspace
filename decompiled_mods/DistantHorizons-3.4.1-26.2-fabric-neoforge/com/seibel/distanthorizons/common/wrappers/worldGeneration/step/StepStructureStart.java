package com.seibel.distanthorizons.common.wrappers.worldGeneration.step;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.DhChunkGenerator;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.DhLitWorldGenRegion;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.ThreadWorldGenParams;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.util.gridList.ArrayGridList;
import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public final class StepStructureStart extends AbstractWorldGenStep {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private static final ChunkStatus STATUS = ChunkStatus.STRUCTURE_STARTS;
   private static final ReentrantLock STRUCTURE_PLACEMENT_LOCK = new ReentrantLock();
   private final DhChunkGenerator dhChunkGen;

   public StepStructureStart(DhChunkGenerator dhChunkGen) {
      this.dhChunkGen = dhChunkGen;
   }

   @Override
   public ChunkStatus getChunkStatus() {
      return STATUS;
   }

   @Override
   public void generateGroup(ThreadWorldGenParams tParams, DhLitWorldGenRegion worldGenRegion, ArrayGridList<ChunkWrapper> chunkWrappers) {
      ArrayList<ChunkWrapper> chunksToGen = this.getChunkWrappersToGenerate(chunkWrappers);
      if (this.dhChunkGen.globalParams.worldOptions.generateStructures()) {
         for (ChunkWrapper chunkWrapper : chunksToGen) {
            ChunkAccess chunk = chunkWrapper.getChunk();
            STRUCTURE_PLACEMENT_LOCK.lock();
            this.dhChunkGen
               .globalParams
               .generator
               .createStructures(
                  this.dhChunkGen.globalParams.registry,
                  this.dhChunkGen.globalParams.mcServerLevel.getChunkSource().getGeneratorState(),
                  tParams.structFeatManager,
                  chunk,
                  this.dhChunkGen.globalParams.structures,
                  this.dhChunkGen.globalParams.mcServerLevel.dimension()
               );

            try {
               tParams.structCheck.onStructureLoad(chunk.getPos(), chunk.getAllStarts());
            } catch (ArrayIndexOutOfBoundsException firstEx) {
               tParams.recreateStructureCheck();

               try {
                  tParams.structCheck.onStructureLoad(chunk.getPos(), chunk.getAllStarts());
               } catch (ArrayIndexOutOfBoundsException secondEx) {
                  LOGGER.error(
                     "Unable to create structure starts for "
                        + chunk.getPos()
                        + ". This is an error with MC's world generation. Ignoring and continuing generation. Error: "
                        + secondEx.getMessage()
                  );
               }
            }

            STRUCTURE_PLACEMENT_LOCK.unlock();
         }
      }
   }
}
