package com.terraformersmc.cinderscapes.block;

import com.terraformersmc.cinderscapes.config.CinderscapesConfig;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import org.jspecify.annotations.Nullable;

@NullMarked
public class PolypiteQuartzBlock extends Block {
   public static final EnumProperty<Direction> DIRECTION = EnumProperty.create("direction", Direction.class);
   private static final Map<Direction, VoxelShape> DIRECTION_TO_SHAPE = new HashMap<>();

   public PolypiteQuartzBlock(Properties settings) {
      super(settings.lightLevel(state -> CinderscapesConfig.INSTANCE.polypiteLuminance));
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{DIRECTION});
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
      Direction placementSide = (Direction)state.getValue(DIRECTION);
      return !Block.isFaceFull(
            level.getBlockState(pos.relative(placementSide)).getCollisionShape(level, pos.relative(placementSide)), placementSide.getOpposite()
         )
         ? Blocks.AIR.defaultBlockState()
         : state;
   }

   public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
      Direction placeSide = context.getClickedFace();
      BlockPos placeOnPos = context.getClickedPos().relative(placeSide.getOpposite());
      BlockState placeOnState = context.getLevel().getBlockState(placeOnPos);
      return Block.isFaceFull(placeOnState.getCollisionShape(context.getLevel(), placeOnPos), placeSide)
         ? (BlockState)this.defaultBlockState().setValue(DIRECTION, placeSide.getOpposite())
         : Blocks.AIR.defaultBlockState();
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return DIRECTION_TO_SHAPE.get(state.getValue(DIRECTION));
   }

   public BlockState stateOf(Direction dir) {
      return (BlockState)this.defaultBlockState().setValue(DIRECTION, dir);
   }

   static {
      DIRECTION_TO_SHAPE.put(Direction.DOWN, Block.box(2.0, 0.0, 2.0, 14.0, 4.0, 14.0));
      DIRECTION_TO_SHAPE.put(Direction.UP, Block.box(2.0, 12.0, 2.0, 14.0, 16.0, 14.0));
      DIRECTION_TO_SHAPE.put(Direction.SOUTH, Block.box(3.0, 5.0, 6.0, 13.0, 13.0, 16.0));
      DIRECTION_TO_SHAPE.put(Direction.NORTH, Block.box(3.0, 5.0, 0.0, 13.0, 13.0, 10.0));
      DIRECTION_TO_SHAPE.put(Direction.EAST, Block.box(6.0, 5.0, 3.0, 16.0, 13.0, 13.0));
      DIRECTION_TO_SHAPE.put(Direction.WEST, Block.box(0.0, 5.0, 3.0, 10.0, 13.0, 13.0));
   }
}
