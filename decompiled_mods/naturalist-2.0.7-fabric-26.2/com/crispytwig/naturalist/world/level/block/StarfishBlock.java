package com.crispytwig.naturalist.world.level.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.MultifaceSpreadeableBlock;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class StarfishBlock extends MultifaceSpreadeableBlock {
   public static final MapCodec<StarfishBlock> CODEC = simpleCodec(StarfishBlock::new);
   public static final BooleanProperty WATERLOGGED = MultifaceSpreadeableBlock.WATERLOGGED;
   private final MultifaceSpreader spreader = new MultifaceSpreader(this);

   public StarfishBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)this.defaultBlockState().setValue(WATERLOGGED, false));
   }

   @NotNull
   public MapCodec<StarfishBlock> codec() {
      return CODEC;
   }

   @NotNull
   public MultifaceSpreader getSpreader() {
      return this.spreader;
   }

   @Nullable
   public BlockState getStateForPlacement(@NotNull BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      return state == null
         ? null
         : (BlockState)state.setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
   }
}
