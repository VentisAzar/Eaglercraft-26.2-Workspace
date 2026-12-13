package com.ishland.c2me.rewrites.chunksystem.common.async_chunkio;

import java.util.BitSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.ChunkPos;

public interface ProtoChunkExtension {
   void setBlendingComputeFuture(CompletableFuture<Void> var1);

   void setBlendingInfo(ChunkPos var1, List<BitSet> var2);

   boolean getNeedBlending();

   void setInitialMainThreadComputeFuture(CompletableFuture<Void> var1);

   CompletableFuture<Void> getInitialMainThreadComputeFuture();
}
