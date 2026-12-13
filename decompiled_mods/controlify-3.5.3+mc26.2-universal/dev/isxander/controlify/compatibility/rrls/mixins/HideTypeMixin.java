package dev.isxander.controlify.compatibility.rrls.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.isxander.controlify.utils.CUtil;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "org.redlance.dima_dencep.mods.rrls.config.HideType")
public class HideTypeMixin {
   @ModifyReturnValue(method = "canHide", at = @At("RETURN"), require = 0)
   @Dynamic
   private boolean preventInitialHide(boolean original, boolean reloading) {
      if (!reloading && original) {
         CUtil.LOGGER.error("Controlify has prevented Remove Reloading Screen (rrls) mod from removing the initial loading screen due to an incompatibility.");
         return false;
      } else {
         return original;
      }
   }
}
