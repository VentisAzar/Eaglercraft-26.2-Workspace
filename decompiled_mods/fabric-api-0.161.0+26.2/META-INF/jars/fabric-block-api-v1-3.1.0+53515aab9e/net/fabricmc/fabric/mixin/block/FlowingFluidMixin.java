package net.fabricmc.fabric.mixin.block;

import net.fabricmc.fabric.api.block.v1.FluidFlowEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin extends Fluid {
   @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
   private void shouldSpreadLiquid(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState target, CallbackInfo ci) {
      if (!(target.getType() instanceof LavaFluid)) {
         if (!((FluidFlowEvents.Allow)FluidFlowEvents.ALLOW.invoker()).allowFlow(level.getFluidState(pos.relative(direction.getOpposite())), level, pos)) {
            ci.cancel();
         }
      }
   }
}
