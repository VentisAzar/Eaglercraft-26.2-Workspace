package net.fabricmc.fabric.mixin.block;

import net.fabricmc.fabric.api.block.v1.FluidFlowEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public abstract class LiquidBlockMixin extends Block {
   public LiquidBlockMixin(Properties properties) {
      super(properties);
   }

   @Inject(method = "shouldSpreadLiquid", at = @At("HEAD"), cancellable = true)
   private void shouldSpreadLiquid(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
      if (!((FluidFlowEvents.Allow)FluidFlowEvents.ALLOW.invoker()).allowFlow(level.getFluidState(pos), level, pos)) {
         cir.setReturnValue(false);
      }
   }
}
