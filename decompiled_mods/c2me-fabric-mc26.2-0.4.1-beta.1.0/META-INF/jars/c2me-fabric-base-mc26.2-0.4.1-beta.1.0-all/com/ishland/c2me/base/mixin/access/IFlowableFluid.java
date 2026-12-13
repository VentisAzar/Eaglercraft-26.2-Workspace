package com.ishland.c2me.base.mixin.access;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FlowingFluid.class)
public interface IFlowableFluid {
   @Invoker("canMaybePassThrough")
   boolean invokeCanFlowThrough(BlockGetter var1, BlockPos var2, BlockState var3, Direction var4, BlockPos var5, BlockState var6, FluidState var7);

   @Invoker("getDropOff")
   int invokeGetLevelDecreasePerBlock(LevelReader var1);

   @Invoker("isWaterHole")
   boolean invokeCanFlowDownTo(BlockGetter var1, BlockPos var2, BlockState var3, BlockPos var4, BlockState var5);

   @Invoker("canHoldSpecificFluid")
   static boolean invokeCanFillWithFluid(BlockGetter world, BlockPos pos, BlockState state, Fluid fluid) {
      throw new AbstractMethodError();
   }

   @Invoker("canPassThroughWall")
   static boolean invokeReceivesFlow(Direction face, BlockGetter world, BlockPos pos, BlockState state, BlockPos fromPos, BlockState fromState) {
      throw new AbstractMethodError();
   }
}
