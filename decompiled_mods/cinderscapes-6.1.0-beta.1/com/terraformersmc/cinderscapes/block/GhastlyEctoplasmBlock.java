package com.terraformersmc.cinderscapes.block;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class GhastlyEctoplasmBlock extends Block {
   public static final EnumProperty<GhastlyEctoplasmBlock.Type> TYPE = EnumProperty.create("type", GhastlyEctoplasmBlock.Type.class);

   public GhastlyEctoplasmBlock(Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(TYPE, GhastlyEctoplasmBlock.Type.BOTTOM));
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(TYPE) == GhastlyEctoplasmBlock.Type.BOTTOM
         ? Block.box(3.0, 2.5, 3.0, 13.0, 16.0, 13.0)
         : Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);
   }

   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      BlockState aboveState = level.getBlockState(pos.above());
      return !level.isEmptyBlock(pos.above()) && Block.isFaceFull(aboveState.getCollisionShape(level, pos.above()), Direction.DOWN)
         || aboveState.getBlock() == this;
   }

   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean notify) {
      level.setBlockAndUpdate(pos, this.evaluateState(state, pos, level));
   }

   public BlockState updateShape(
      BlockState state,
      LevelReader level,
      ScheduledTickAccess tickView,
      BlockPos pos,
      Direction direction,
      BlockPos neighborPos,
      BlockState neighborState,
      RandomSource random
   ) {
      return this.evaluateState(state, pos, level);
   }

   public BlockState evaluateState(BlockState currentState, BlockPos currentPos, LevelReader level) {
      BlockState aboveState = level.getBlockState(currentPos.above());
      BlockState belowState = level.getBlockState(currentPos.below());
      BlockState twoBelowState = level.getBlockState(currentPos.below(2));
      if (!this.canSurvive(currentState, level, currentPos)) {
         return Blocks.AIR.defaultBlockState();
      } else if (aboveState.getBlock() != this && belowState.getBlock() == this && twoBelowState.getBlock() == this) {
         return (BlockState)currentState.setValue(TYPE, GhastlyEctoplasmBlock.Type.TOP);
      } else {
         return belowState.getBlock() != this
            ? (BlockState)currentState.setValue(TYPE, GhastlyEctoplasmBlock.Type.BOTTOM)
            : (BlockState)currentState.setValue(TYPE, GhastlyEctoplasmBlock.Type.MIDDLE);
      }
   }

   public BlockState typeOf(GhastlyEctoplasmBlock.Type type) {
      return (BlockState)this.defaultBlockState().setValue(TYPE, type);
   }

   public void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{TYPE});
   }

   public enum Type implements StringRepresentable {
      TOP,
      MIDDLE,
      BOTTOM;

      public String getSerializedName() {
         return this.toString().toLowerCase(Locale.ROOT);
      }
   }
}
