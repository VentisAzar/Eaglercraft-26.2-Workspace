package com.ishland.c2me.base.common.theinterface;

import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.ChunkPos;

public interface IDirectStorage {
   CompletableFuture<Void> setRawChunkData(ChunkPos var1, byte[] var2);

   CompletableFuture<Void> setRawChunkData(ChunkPos var1, CompletableFuture<byte[]> var2);
}
