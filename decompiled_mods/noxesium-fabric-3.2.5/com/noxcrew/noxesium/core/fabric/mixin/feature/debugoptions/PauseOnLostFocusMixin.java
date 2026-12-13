package com.noxcrew.noxesium.core.fabric.mixin.feature.debugoptions;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.feature.DebugOption;
import com.noxcrew.noxesium.core.registry.CommonGameComponentTypes;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class PauseOnLostFocusMixin {
   @WrapOperation(method = "pauseIfInactive", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Options;pauseOnLostFocus:Z"))
   private boolean restrictPauseOnLostFocus(Options instance, Operation<Boolean> original) {
      List<Integer> restrictedOptions = (List<Integer>)GameComponents.getInstance().noxesium$getComponent(CommonGameComponentTypes.RESTRICT_DEBUG_OPTIONS);
      return restrictedOptions != null && restrictedOptions.contains(DebugOption.PAUSE_ON_LOST_FOCUS.getKeyCode())
         ? true
         : (Boolean)original.call(new Object[]{instance});
   }
}
