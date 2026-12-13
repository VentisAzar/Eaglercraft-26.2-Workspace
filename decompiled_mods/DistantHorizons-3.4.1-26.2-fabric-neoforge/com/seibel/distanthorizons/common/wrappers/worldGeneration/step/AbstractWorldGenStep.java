package com.seibel.distanthorizons.common.wrappers.worldGeneration.step;

import com.seibel.distanthorizons.common.wrappers.chunk.ChunkWrapper;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.mimicObject.DhLitWorldGenRegion;
import com.seibel.distanthorizons.common.wrappers.worldGeneration.params.ThreadWorldGenParams;
import com.seibel.distanthorizons.core.util.gridList.ArrayGridList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public abstract class AbstractWorldGenStep {
   public abstract void generateGroup(ThreadWorldGenParams var1, DhLitWorldGenRegion var2, ArrayGridList<ChunkWrapper> var3);

   public abstract ChunkStatus getChunkStatus();

   protected ArrayList<ChunkWrapper> getChunkWrappersToGenerate(List<ChunkWrapper> chunkWrappers) {
      ArrayList<ChunkWrapper> chunkWrappersToGenerate = new ArrayList<>(chunkWrappers.size());

      for (ChunkWrapper chunkWrapper : chunkWrappers) {
         ChunkAccess chunk = chunkWrapper.getChunk();
         if (!chunkWrapper.getStatus().isOrAfter(this.getChunkStatus()) && chunk instanceof ProtoChunk) {
            chunkWrapper.trySetStatus(this.getChunkStatus());
            chunkWrappersToGenerate.add(chunkWrapper);
         }
      }

      return chunkWrappersToGenerate;
   }
}
