package com.crispytwig.naturalist.world.level.block;

import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistMobVariants;
import com.crispytwig.naturalist.world.entity.animal.butterfly.Butterfly;
import com.crispytwig.naturalist.world.entity.variant.MobVariantUtil;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ChrysalisBlock extends HorizontalDirectionalBlock {
   public static final MapCodec<ChrysalisBlock> CODEC = simpleCodec(ChrysalisBlock::new);
   public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
   protected static final VoxelShape[] EAST_AABB = new VoxelShape[]{
      Block.box(11.0, 7.0, 6.0, 15.0, 12.0, 10.0),
      Block.box(9.0, 5.0, 5.0, 15.0, 12.0, 11.0),
      Block.box(7.0, 3.0, 4.0, 15.0, 12.0, 12.0),
      Block.box(7.0, 3.0, 4.0, 15.0, 12.0, 12.0)
   };
   protected static final VoxelShape[] WEST_AABB = new VoxelShape[]{
      Block.box(1.0, 7.0, 6.0, 5.0, 12.0, 10.0),
      Block.box(1.0, 5.0, 5.0, 7.0, 12.0, 11.0),
      Block.box(1.0, 3.0, 4.0, 9.0, 12.0, 12.0),
      Block.box(1.0, 3.0, 4.0, 9.0, 12.0, 12.0)
   };
   protected static final VoxelShape[] NORTH_AABB = new VoxelShape[]{
      Block.box(6.0, 7.0, 1.0, 10.0, 12.0, 5.0),
      Block.box(5.0, 5.0, 1.0, 11.0, 12.0, 7.0),
      Block.box(4.0, 3.0, 1.0, 12.0, 12.0, 9.0),
      Block.box(4.0, 3.0, 1.0, 12.0, 12.0, 9.0)
   };
   protected static final VoxelShape[] SOUTH_AABB = new VoxelShape[]{
      Block.box(6.0, 7.0, 11.0, 10.0, 12.0, 15.0),
      Block.box(5.0, 5.0, 9.0, 11.0, 12.0, 15.0),
      Block.box(4.0, 3.0, 7.0, 12.0, 12.0, 15.0),
      Block.box(4.0, 3.0, 7.0, 12.0, 12.0, 15.0)
   };

   public ChrysalisBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(AGE, 0));
   }

   @NotNull
   protected MapCodec<ChrysalisBlock> codec() {
      return CODEC;
   }

   public boolean isRandomlyTicking(@NotNull BlockState state) {
      return true;
   }

   public void randomTick(@NotNull BlockState state, @NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull RandomSource random) {
      int age = (Integer)state.getValue(AGE);
      if (age < 3) {
         if (level.getRandom().nextInt(5) == 0) {
            level.setBlock(pos, (BlockState)state.setValue(AGE, age + 1), 2);
         }
      } else {
         level.removeBlock(pos, false);
         level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
         level.levelEvent(2001, pos, Block.getId(state));
         Butterfly butterfly = (Butterfly)NaturalistEntityTypes.BUTTERFLY.get().create(level, EntitySpawnReason.TRIGGERED);
         if (butterfly != null) {
            MobVariantUtil.selectVariantForSpawn(level, pos, NaturalistMobVariants.BUTTERFLY_VARIANT).ifPresent(butterfly::setVariant);
            butterfly.snapTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0F, 0.0F);
            level.addFreshEntity(butterfly);
         }
      }
   }

   public boolean canSurvive(BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos) {
      BlockState facingState = level.getBlockState(pos.relative((Direction)state.getValue(FACING)));
      return facingState.is(BlockTags.LOGS);
   }

   @NotNull
   public VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context) {
      int age = (Integer)state.getValue(AGE);

      return switch ((Direction)state.getValue(FACING)) {
         case SOUTH -> SOUTH_AABB[age];
         case WEST -> WEST_AABB[age];
         case EAST -> EAST_AABB[age];
         default -> NORTH_AABB[age];
      };
   }

   @Nullable
   public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
      BlockState state = this.defaultBlockState();
      LevelReader level = context.getLevel();
      BlockPos pos = context.getClickedPos();

      for (Direction direction : context.getNearestLookingDirections()) {
         if (direction.getAxis().isHorizontal()) {
            state = (BlockState)state.setValue(FACING, direction);
            if (state.canSurvive(level, pos)) {
               return state;
            }
         }
      }

      return null;
   }

   @NotNull
   protected BlockState updateShape(
      @NotNull BlockState state,
      @NotNull LevelReader level,
      @NotNull ScheduledTickAccess ticks,
      @NotNull BlockPos currentPos,
      @NotNull Direction facing,
      @NotNull BlockPos facingPos,
      @NotNull BlockState facingState,
      @NotNull RandomSource random
   ) {
      return facing == state.getValue(FACING) && !state.canSurvive(level, currentPos)
         ? Blocks.AIR.defaultBlockState()
         : super.updateShape(state, level, ticks, currentPos, facing, facingPos, facingState, random);
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, AGE});
   }
}
