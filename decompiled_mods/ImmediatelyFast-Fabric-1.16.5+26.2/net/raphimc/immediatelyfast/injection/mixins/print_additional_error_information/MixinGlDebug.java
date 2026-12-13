package net.raphimc.immediatelyfast.injection.mixins.print_additional_error_information;

import com.mojang.blaze3d.opengl.GlDebug;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GlDebug.class)
public abstract class MixinGlDebug {
   @Unique
   private static long immediatelyFast$lastTime;

   @ModifyVariable(method = "enableDebugCallback", at = @At("HEAD"), name = "debugSynchronousGlLogs", argsOnly = true)
   private static boolean enableSyncDebug(boolean debugSynchronousGlLogs) {
      return true;
   }

   @Redirect(method = "printDebugLog", at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;info(Ljava/lang/String;Ljava/lang/Object;)V"))
   private void appendStackTrace(Logger instance, String message, Object argument) {
      if (System.currentTimeMillis() - immediatelyFast$lastTime > 1000L) {
         immediatelyFast$lastTime = System.currentTimeMillis();
         instance.info(message, argument, new Exception());
      } else {
         instance.info(message, argument);
      }
   }
}
