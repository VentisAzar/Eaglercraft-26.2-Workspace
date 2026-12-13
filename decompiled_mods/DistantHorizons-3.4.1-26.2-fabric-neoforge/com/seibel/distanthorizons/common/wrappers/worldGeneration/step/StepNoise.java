package com.seibel.distanthorizons.common.wrappers.worldGeneration.step;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.DhChunkGenerator;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.DhLitWorldGenRegion;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.ThreadWorldGenParams;
import com.seibel.distanthorizons.core.util.gridList.ArrayGridList;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.blending.Blender;

public final class StepNoise extends AbstractWorldGenStep {
   private static final ChunkStatus STATUS = ChunkStatus.NOISE;
   private final DhChunkGenerator dhChunkGen;

   public StepNoise(DhChunkGenerator dhChunkGen) {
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
         chunk = this.dhChunkGen
            .confirmFutureWasRunSynchronously(
               this.dhChunkGen
                  .globalParams
                  .generator
                  .fillFromNoise(
                     Blender.of(worldGenRegion), this.dhChunkGen.globalParams.randomState, tParams.structFeatManager.forWorldGenRegion(worldGenRegion), chunk
                  )
            );
      }
   }
}
