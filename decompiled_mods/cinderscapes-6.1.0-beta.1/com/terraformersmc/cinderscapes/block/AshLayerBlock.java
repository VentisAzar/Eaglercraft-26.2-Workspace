package com.terraformersmc.cinderscapes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class AshLayerBlock extends SnowLayerBlock {
   public AshLayerBlock(Properties settings) {
      super(settings);
   }

   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
   }
}
