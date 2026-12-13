package dev.isxander.controlify.mixins.feature.patches.sprintfix;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Definitions;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.isxander.controlify.Controlify;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
   @WrapOperation(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/ClientInput;hasForwardImpulse()Z"))
   private boolean requireSignificantImpulseToSprint(ClientInput instance, Operation<Boolean> original) {
      return Controlify.instance().currentInputMode().isController()
            && !Controlify.instance().config().getSettings().globalSettings().shouldUseKeyboardMovement()
         ? this.hasSignificantForwardImpulse(instance)
         : (Boolean)original.call(new Object[]{instance});
   }

   @WrapOperation(method = "aiStep", at = @At("MIXINEXTRAS:EXPRESSION"))
   @Definitions(
      {
            @Definition(id = "hasForwardImpulseLocal", local = @Local(type = boolean.class, name = "hasForwardImpulse")),
            @Definition(id = "input", field = "Lnet/minecraft/client/player/LocalPlayer;input:Lnet/minecraft/client/player/ClientInput;"),
            @Definition(id = "hasForwardImpulse", method = "Lnet/minecraft/client/player/ClientInput;hasForwardImpulse()Z")
      }
   )
   @Expression("hasForwardImpulseLocal = @(this.input.hasForwardImpulse())")
   private boolean requireSignificantImpulseToDoubleTapSprint(ClientInput instance, Operation<Boolean> original) {
      return Controlify.instance().currentInputMode().isController()
            && !Controlify.instance().config().getSettings().globalSettings().shouldUseKeyboardMovement()
         ? this.hasSignificantForwardImpulse(instance)
         : (Boolean)original.call(new Object[]{instance});
   }

   @Unique
   private boolean hasSignificantForwardImpulse(ClientInput input) {
      return input.getMoveVector().y >= 0.8F;
   }
}
