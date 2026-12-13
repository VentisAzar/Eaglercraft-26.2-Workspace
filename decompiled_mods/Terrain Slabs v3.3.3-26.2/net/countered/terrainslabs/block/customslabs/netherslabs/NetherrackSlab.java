package net.countered.terrainslabs.block.customslabs.netherslabs;

import net.countered.terrainslabs.block.customslabs.CustomSlab;
import net.countered.terrainslabs.registries.ModBlocksRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.SlabType;

public class NetherrackSlab extends CustomSlab implements BonemealableBlock {
   public NetherrackSlab(Properties properties) {
      super(properties);
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      if (!level.getBlockState(pos.above()).propagatesSkylightDown()) {
         return false;
      }

      for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
         if (level.getBlockState(blockPos).is(BlockTags.NYLIUM)) {
            return true;
         }
      }

      return false;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return true;
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      boolean hasWarped = false;
      boolean hasCrimson = false;

      for (BlockPos blockPos : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
         BlockState blockState = level.getBlockState(blockPos);
         if (blockState.is(Blocks.WARPED_NYLIUM) || blockState.is((Block)ModBlocksRegistry.WARPED_NYLIUM_SLAB.get())) {
            hasWarped = true;
         }

         if (blockState.is(Blocks.CRIMSON_NYLIUM) || blockState.is((Block)ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get())) {
            hasCrimson = true;
         }

         if (hasWarped && hasCrimson) {
            break;
         }
      }

      BlockState newState = null;
      if (hasWarped && hasCrimson) {
         newState = random.nextBoolean()
            ? ((Block)ModBlocksRegistry.WARPED_NYLIUM_SLAB.get()).defaultBlockState()
            : ((Block)ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get()).defaultBlockState();
      } else if (hasWarped) {
         newState = ((Block)ModBlocksRegistry.WARPED_NYLIUM_SLAB.get()).defaultBlockState();
      } else if (hasCrimson) {
         newState = ((Block)ModBlocksRegistry.CRIMSON_NYLIUM_SLAB.get()).defaultBlockState();
      }

      if (newState != null) {
         SlabType slabType = (SlabType)state.getValue(SlabBlock.TYPE);
         newState = (BlockState)newState.setValue(SlabBlock.TYPE, slabType);
         level.setBlock(pos, newState, 3);
      }
   }
}
