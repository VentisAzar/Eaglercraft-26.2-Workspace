package dev.isxander.controlify.mixins.feature.virtualmouse;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.bindings.ControlifyBindings;
import dev.isxander.controlify.controller.ControllerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InputConstants.class)
public class InputConstantsMixin {
   @ModifyReturnValue(method = "isKeyDown", at = @At("RETURN"))
   private static boolean modifyIsKeyDown(boolean keyDown, @Local(argsOnly = true, name = "key") int key) {
      if (key == 340) {
         ControllerEntity controller = Controlify.instance().getCurrentController().orElse(null);
         return controller == null
            ? keyDown
            : keyDown || ControlifyBindings.VMOUSE_SHIFT_CLICK.on(controller).digitalNow() || ControlifyBindings.VMOUSE_SHIFT.on(controller).digitalNow();
      } else {
         return keyDown;
      }
   }
}
