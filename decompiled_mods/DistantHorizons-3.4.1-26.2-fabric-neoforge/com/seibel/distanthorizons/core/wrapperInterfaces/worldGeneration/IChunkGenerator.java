package com.seibel.distanthorizons.core.wrapperInterfaces.worldGeneration;

import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiDistantGeneratorMode;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.core.wrapperInterfaces.chunk.IChunkWrapper;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

public interface IChunkGenerator extends AutoCloseable {
   void updateAllFutures();

   CompletableFuture<Void> queueGenEvent(
      int var1, int var2, int var3, EDhApiDistantGeneratorMode var4, EDhApiWorldGenerationStep var5, ExecutorService var6, Consumer<IChunkWrapper> var7
   );

   @Override
   void close();
}
