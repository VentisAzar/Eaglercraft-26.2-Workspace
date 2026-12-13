package com.crispytwig.naturalist.world.level.block;

import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.world.item.GlowGoopItem;
import java.util.Objects;
import java.util.function.ToIntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GlowGoopBlock extends Block implements SimpleWaterloggedBlock {
   public static final int MIN_GOOP = 1;
   public static final int MAX_GOOP = 3;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   @NotNull
   public static final ToIntFunction<BlockState> LIGHT_EMISSION = blockState -> (Integer)blockState.getValue(GlowGoopBlock.GOOP) * 5;
   public static final IntegerProperty GOOP = IntegerProperty.create("goop", 1, 3);

   public GlowGoopBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(GOOP, 1)).setValue(WATERLOGGED, false));
   }

   private void decreaseGoop(Level level, BlockPos pos, BlockState state) {
      level.playSound(null, pos, SoundEvents.HONEY_BLOCK_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.2F);
      int i = (Integer)state.getValue(GOOP);
      if (i <= 1) {
         level.destroyBlock(pos, false);
      } else {
         level.setBlock(pos, (BlockState)state.setValue(GOOP, i - 1), 2);
         level.gameEvent(GameEvent.BLOCK_DESTROY, pos, Context.of(state));
         level.levelEvent(2001, pos, Block.getId(state));
      }
   }

   public void playerDestroy(
      @NotNull Level level,
      @NotNull Player player,
      @NotNull BlockPos pos,
      @NotNull BlockState state,
      @Nullable BlockEntity blockEntity,
      @NotNull ItemStack tool
   ) {
      super.playerDestroy(level, player, pos, state, blockEntity, tool);
      this.decreaseGoop(level, pos, state);
   }

   @NotNull
   protected ItemStack getCloneItemStack(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState state, boolean includeData) {
      return ((GlowGoopItem)NaturalistRegistry.GLOW_GOOP.get()).asItem().getDefaultInstance();
   }

   public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
      BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
      if (blockState.is(this)) {
         return (BlockState)blockState.setValue(GOOP, Math.min(3, (Integer)blockState.getValue(GOOP) + 1));
      }

      boolean bl = context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER;
      return (BlockState)Objects.requireNonNull(super.getStateForPlacement(context)).setValue(WATERLOGGED, bl);
   }

   @NotNull
   protected FluidState getFluidState(@NotNull BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   protected boolean canBeReplaced(BlockState state, @NotNull BlockPlaceContext context) {
      ItemStack stack = context.getItemInHand();
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      int currentGoop = (Integer)state.getValue(GOOP);
      if (stack.is(this.asItem()) && !context.isSecondaryUseActive() && currentGoop < 3) {
         return true;
      }

      if (!stack.is(this.asItem())) {
         if (!level.isClientSide()) {
            popResource(level, pos, new ItemStack((ItemLike)NaturalistRegistry.GLOW_GOOP.get(), currentGoop));
            level.removeBlock(pos, false);
         }

         return true;
      } else {
         return super.canBeReplaced(state, context);
      }
   }

   protected void createBlockStateDefinition(@NotNull Builder<Block, BlockState> builder) {
      builder.add(new Property[]{GOOP, WATERLOGGED});
   }

   @NotNull
   protected RenderShape getRenderShape(@NotNull BlockState state) {
      return RenderShape.INVISIBLE;
   }

   protected boolean isPathfindable(@NotNull BlockState state, @NotNull PathComputationType type) {
      return true;
   }

   @NotNull
   protected VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, CollisionContext context) {
      return NaturalistRegistry.GLOW_GOOP != null && context.isHoldingItem((Item)NaturalistRegistry.GLOW_GOOP.get()) ? Shapes.block() : Shapes.empty();
   }

   protected float getShadeBrightness(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos) {
      return 1.0F;
   }
}
