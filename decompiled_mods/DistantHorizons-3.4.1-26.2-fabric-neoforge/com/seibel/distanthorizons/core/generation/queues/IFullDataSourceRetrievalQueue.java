package com.seibel.distanthorizons.core.generation.queues;

import com.seibel.distanthorizons.core.generation.tasks.DataSourceRetrievalResult;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.util.objects.RollingAverage;
import java.io.Closeable;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface IFullDataSourceRetrievalQueue extends Closeable {
   byte lowestDataDetail();

   byte highestDataDetail();

   String getRetrievalTypeName();

   void startAndSetTargetPos(DhBlockPos2D var1);

   boolean getCanRegenerate();

   void setCanRegenerate(boolean var1);

   void removeRetrievalRequestIf(DhSectionPos.IPrimitiveLongConsumer var1);

   boolean requestPosExistsWhere(DhSectionPos.IPrimitiveLongConsumer var1);

   CompletableFuture<DataSourceRetrievalResult> submitRetrievalTask(long var1, byte var3);

   CompletableFuture<Void> startClosingAsync(boolean var1, boolean var2);

   @Override
   void close();

   int getWaitingTaskCount();

   int getInProgressTaskCount();

   int getQueuedChunkCount();

   long getRetrievalEstimatedRemainingChunkCount();

   void setRetrievalEstimatedRemainingChunkCount(long var1);

   void addDebugMenuStringsToList(List<String> var1);

   RollingAverage getRollingAverageChunkGenTimeInMs();
}
