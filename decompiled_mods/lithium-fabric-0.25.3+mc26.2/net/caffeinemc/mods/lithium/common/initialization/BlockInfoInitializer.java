package net.caffeinemc.mods.lithium.common.initialization;

import net.caffeinemc.mods.lithium.common.ai.pathing.BlockStatePathingCache;
import net.caffeinemc.mods.lithium.common.block.BlockStateFlagHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockInfoInitializer {
   public static void initializeBlockInfo() {
      if (BlockStatePathingCache.class.isAssignableFrom(BlockState.class)) {
         for (BlockState blockState : Block.BLOCK_STATE_REGISTRY) {
            ((BlockStatePathingCache)blockState).lithium$initializePathNodeTypeCache();
         }
      }

      if (BlockStateFlagHolder.class.isAssignableFrom(BlockState.class)) {
         for (BlockState blockState : Block.BLOCK_STATE_REGISTRY) {
            ((BlockStateFlagHolder)blockState).lithium$initializeFlags();
         }
      }
   }
}
