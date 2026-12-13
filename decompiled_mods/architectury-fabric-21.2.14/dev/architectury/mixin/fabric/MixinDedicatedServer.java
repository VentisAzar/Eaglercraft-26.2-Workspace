package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DedicatedServer.class)
public class MixinDedicatedServer {
   @Inject(method = "initServer", at = @At("RETURN"), cancellable = true)
   private void initServer(CallbackInfoReturnable<Boolean> cir) {
      if (cir.getReturnValueZ()) {
         LifecycleEvent.SERVER_STARTING.invoker().stateChanged((MinecraftServer)this);
      }
   }
}
