package com.seibel.distanthorizons.neoforge.mixins.server;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.core.util.objects.RunOnThisThreadExecutorService;
import java.util.concurrent.Executor;
import net.minecraft.TracingExecutor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TracingExecutor.class)
public class MixinTracingExecutor {
   @Inject(method = "forName(Ljava/lang/String;)Ljava/util/concurrent/Executor;", at = @At("HEAD"), cancellable = true)
   private void forName(String executorName, CallbackInfoReturnable<Executor> ci) {
      if (DhApi.isDhThread()) {
         ci.setReturnValue(new RunOnThisThreadExecutorService());
      }
   }
}
