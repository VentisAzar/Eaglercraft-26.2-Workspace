package com.seibel.distanthorizons.fabric.mixins.client;

import com.seibel.distanthorizons.common.commonMixins.DhUpdateScreenBase;
import com.seibel.distanthorizons.core.jar.updater.SelfUpdater;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
   @Unique
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   @Unique
   private ClientLevel lastLevel;

   @Redirect(
      method = "Lnet/minecraft/client/Minecraft;onGameLoadFinished(Lnet/minecraft/client/GameLoadCookie;)V",
      at = @At(value = "INVOKE", target = "Ljava/lang/Runnable;run()V")
   )
   private void buildInitialScreens(Runnable runnable) {
      DhUpdateScreenBase.tryShowUpdateScreenAndRunAutoUpdateStartup(runnable);
      runnable.run();
   }

   @Inject(at = @At("HEAD"), method = "close()V")
   public void close(CallbackInfo ci) {
      SelfUpdater.onClose();
   }
}
