package net.countered.terrainslabs.block.customslabs;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;

public class CustomSlab extends SlabBlock {
   public static final BooleanProperty GENERATED = BooleanProperty.create("generated");

   public CustomSlab(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(TYPE, SlabType.BOTTOM)).setValue(WATERLOGGED, false))
            .setValue(GENERATED, false)
      );
   }

   protected static void replaceWithSlabPreserveType(Level level, BlockPos pos, BlockState currentState, Block targetSlab) {
      SlabType slabType = (SlabType)currentState.getValue(TYPE);
      level.setBlockAndUpdate(pos, (BlockState)targetSlab.defaultBlockState().setValue(TYPE, slabType));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TYPE, WATERLOGGED, GENERATED});
   }
}
