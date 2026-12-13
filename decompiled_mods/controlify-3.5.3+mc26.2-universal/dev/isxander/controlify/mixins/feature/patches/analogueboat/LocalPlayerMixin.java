package dev.isxander.controlify.mixins.feature.patches.analogueboat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.isxander.controlify.Controlify;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.fixes.boatfix.AnalogBoatInput;
import dev.isxander.controlify.ingame.InGameInputHandler;
import dev.isxander.controlify.utils.MthExt;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
   @Shadow
   public ClientInput input;

   @WrapOperation(method = "rideTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;setInput(ZZZZ)V"))
   private void useAnalogInput(AbstractBoat boat, boolean left, boolean right, boolean up, boolean down, Operation<Void> original) {
      if (ControlifyApi.get().currentInputMode().isController() && !Controlify.instance().config().getSettings().globalSettings().shouldUseKeyboardMovement()) {
         Vec2 moveVec = InGameInputHandler.getMoveVec(this.input);
         float forwardImpulse = moveVec.y;
         float rightImpulse = -moveVec.x;
         float deadzone = 0.1F;
         float onlyRightImpulseAbs = Math.max(0.0F, rightImpulse);
         float onlyLeftImpulseAbs = -Math.min(0.0F, rightImpulse);
         onlyRightImpulseAbs = onlyRightImpulseAbs < deadzone ? 0.0F : MthExt.remap(onlyRightImpulseAbs, deadzone, 1.0F, 0.0F, 1.0F);
         onlyLeftImpulseAbs = onlyLeftImpulseAbs < deadzone ? 0.0F : MthExt.remap(onlyLeftImpulseAbs, deadzone, 1.0F, 0.0F, 1.0F);
         rightImpulse = onlyRightImpulseAbs - onlyLeftImpulseAbs;
         ((AnalogBoatInput)boat).controlify$setAnalogInput(forwardImpulse, rightImpulse);
      } else {
         original.call(new Object[]{boat, left, right, up, down});
      }
   }
}
