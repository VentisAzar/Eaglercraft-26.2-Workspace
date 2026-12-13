package net.caffeinemc.mods.lithium.common.tracking.block;

import net.caffeinemc.mods.lithium.common.block.BlockListeningSection;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;

public interface BlockChangeTracker {
   boolean setChanged(BlockListeningSection var1, int var2, int var3, int var4, BlockState var5, BlockState var6);

   void onChunkSectionInvalidated(SectionPos var1);
}
