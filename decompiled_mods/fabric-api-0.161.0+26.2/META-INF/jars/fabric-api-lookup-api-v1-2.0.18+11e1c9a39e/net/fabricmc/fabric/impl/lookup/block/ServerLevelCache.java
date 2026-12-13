package net.fabricmc.fabric.impl.lookup.block;

import net.minecraft.core.BlockPos;

public interface ServerLevelCache {
   void fabric_registerCache(BlockPos var1, BlockApiCacheImpl<?, ?> var2);

   void fabric_invalidateCache(BlockPos var1);
}
