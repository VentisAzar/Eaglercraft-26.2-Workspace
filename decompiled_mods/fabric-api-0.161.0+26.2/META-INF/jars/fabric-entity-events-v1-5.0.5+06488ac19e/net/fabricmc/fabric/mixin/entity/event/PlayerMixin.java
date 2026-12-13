package net.fabricmc.fabric.mixin.entity.event;

import com.mojang.datafixers.util.Either;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
abstract class PlayerMixin {
   @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
   private void onStartSleepInBed(BlockPos pos, CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> info) {
      BedSleepingProblem failureReason = ((EntitySleepEvents.AllowSleeping)EntitySleepEvents.ALLOW_SLEEPING.invoker()).allowSleep((Player)this, pos);
      if (failureReason != null) {
         info.setReturnValue(Either.left(failureReason));
      }
   }

   @Inject(method = "isSleepingLongEnough", at = @At("RETURN"), cancellable = true)
   private void onIsSleepingLongEnough(CallbackInfoReturnable<Boolean> info) {
      if (info.getReturnValueZ()) {
         info.setReturnValue(((EntitySleepEvents.AllowResettingTime)EntitySleepEvents.ALLOW_RESETTING_TIME.invoker()).allowResettingTime((Player)this));
      }
   }
}
