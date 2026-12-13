package com.crispytwig.naturalist.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

public class TeddyBearBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<TeddyBearBlock> CODEC = simpleCodec(TeddyBearBlock::new);
   private static final VoxelShape X_AXIS_AABB = Block.box(3.0, 0.0, 2.0, 13.0, 15.0, 14.0);
   private static final VoxelShape Z_AXIS_AABB = Block.box(2.0, 0.0, 3.0, 14.0, 15.0, 13.0);

   public TeddyBearBlock(Properties properties) {
      super(properties);
   }

   @NotNull
   protected MapCodec<TeddyBearBlock> codec() {
      return CODEC;
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   @NotNull
   public VoxelShape getShape(BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      return ((Direction)state.getValue(FACING)).getAxis() == Axis.X ? X_AXIS_AABB : Z_AXIS_AABB;
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING});
   }
}
