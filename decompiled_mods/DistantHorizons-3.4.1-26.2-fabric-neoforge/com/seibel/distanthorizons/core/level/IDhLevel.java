package com.seibel.distanthorizons.core.level;

import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.file.fullDatafile.GeneratedFullDataSourceProvider;
import com.seibel.distanthorizons.core.file.fullDatafile.V2.FullDataSourceProviderV2;
import com.seibel.distanthorizons.core.file.structure.ISaveStructure;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.render.RenderBufferHandler;
import com.seibel.distanthorizons.core.render.renderer.GenericRenderHandler;
import com.seibel.distanthorizons.core.sql.dto.BeaconBeamDTO;
import com.seibel.distanthorizons.core.sql.repo.BeaconBeamRepo;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface IDhLevel extends AutoCloseable, GeneratedFullDataSourceProvider.IOnWorldGenCompleteListener {
   @NotNull
   ILevelWrapper getLevelWrapper();

   int getChunkHash(DhChunkPos var1);

   void updateChunkAsync(IChunkWrapper var1, int var2);

   default void updateBeaconBeamsForChunk(IChunkWrapper chunkToUpdate, ArrayList<IChunkWrapper> nearbyChunkList) {
      List<BeaconBeamDTO> activeBeamList = chunkToUpdate.getAllActiveBeacons(nearbyChunkList);
      this.updateBeaconBeamsForChunkPos(chunkToUpdate.getChunkPos(), activeBeamList);
   }

   void updateBeaconBeamsForChunkPos(DhChunkPos var1, List<BeaconBeamDTO> var2);

   void updateBeaconBeamsForSectionPos(long var1, List<BeaconBeamDTO> var3);

   @Nullable
   BeaconBeamRepo getBeaconBeamRepo();

   FullDataSourceProviderV2 getFullDataProvider();

   ISaveStructure getSaveStructure();

   CompletableFuture<Void> updateDataSourcesAsync(FullDataSourceV2 var1);

   void addDebugMenuStringsToList(List<String> var1);

   @Nullable
   GenericRenderHandler getGenericRendererRegister();

   @Nullable
   RenderBufferHandler getRenderBufferHandler();
}
