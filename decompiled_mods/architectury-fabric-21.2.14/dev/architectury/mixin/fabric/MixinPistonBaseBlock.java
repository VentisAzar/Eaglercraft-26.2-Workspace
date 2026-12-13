package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.BlockEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonBaseBlock.class)
public class MixinPistonBaseBlock {
   @Inject(
      method = "triggerEvent",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getRandom()Lnet/minecraft/util/RandomSource;", shift = Shift.AFTER),
      cancellable = true
   )
   private void pistonPre(BlockState state, Level level, BlockPos pos, int id, int param, CallbackInfoReturnable<Boolean> cir) {
      if (BlockEvent.PISTON_PRE.invoker().piston(level, pos, (Direction)state.getValue(DirectionalBlock.FACING), id == 0).isFalse()) {
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "triggerEvent", at = @At("RETURN"))
   private void pistonPost(BlockState state, Level level, BlockPos pos, int id, int param, CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ()) {
         BlockEvent.PISTON_POST.invoker().piston(level, pos, (Direction)state.getValue(DirectionalBlock.FACING), id == 0);
      }
   }
}
