package net.fabricmc.fabric.mixin.event.lifecycle;

import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {
   @Inject(
      method = "tick",
      at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ServerLevel;handlingTick:Z", opcode = 181, ordinal = 0, shift = Shift.AFTER)
   )
   private void startLevelTick(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
      ((ServerTickEvents.StartLevelTick)ServerTickEvents.START_LEVEL_TICK.invoker()).onStartTick((ServerLevel)this);
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void endLevelTick(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
      ((ServerTickEvents.EndLevelTick)ServerTickEvents.END_LEVEL_TICK.invoker()).onEndTick((ServerLevel)this);
   }
}
