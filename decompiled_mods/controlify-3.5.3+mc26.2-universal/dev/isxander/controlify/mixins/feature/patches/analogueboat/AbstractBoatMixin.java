package dev.isxander.controlify.mixins.feature.patches.analogueboat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.isxander.controlify.fixes.boatfix.AnalogBoatInput;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBoat.class)
public abstract class AbstractBoatMixin implements AnalogBoatInput {
   @Shadow
   private float deltaRotation;
   @Shadow
   private boolean inputLeft;
   @Shadow
   private boolean inputRight;
   @Shadow
   private boolean inputUp;
   @Shadow
   private boolean inputDown;
   @Unique
   private float analogForward;
   @Unique
   private float analogRight;
   @Unique
   private boolean usingAnalogInput;

   @Inject(method = "controlBoat", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;getYRot()F", ordinal = 0))
   private void rotateBoatAnalog(CallbackInfo ci) {
      if (this.usingAnalogInput) {
         this.deltaRotation = this.deltaRotation + this.analogRight;
      }
   }

   @ModifyVariable(method = "controlBoat", at = @At(value = "STORE", ordinal = 0), name = "acceleration")
   private float forwardBoatAnalog(float acceleration) {
      if (!this.usingAnalogInput) {
         return acceleration;
      }

      float velocity = this.analogForward > 0.0F ? this.analogForward * 0.04F : this.analogForward * 0.005F;
      return acceleration + velocity;
   }

   @ModifyExpressionValue(
      method = "controlBoat",
      at = {
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;inputLeft:Z", opcode = 180, ordinal = 0),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;inputRight:Z", opcode = 180, ordinal = 0),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;inputUp:Z", opcode = 180, ordinal = 1),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/vehicle/boat/AbstractBoat;inputDown:Z", opcode = 180, ordinal = 1)
      }
   )
   private boolean shouldDoDigitalInput(boolean original) {
      return !this.usingAnalogInput && original;
   }

   @Override
   public void controlify$setAnalogInput(float forward, float right) {
      this.usingAnalogInput = true;
      this.analogForward = forward;
      this.analogRight = right;
      this.inputLeft = right < 0.0F;
      this.inputRight = right > 0.0F;
      this.inputUp = forward > 0.0F;
      this.inputDown = forward < 0.0F;
   }

   @Inject(method = "setInput", at = @At("HEAD"))
   private void onUseDigitalInput(boolean left, boolean right, boolean up, boolean down, CallbackInfo ci) {
      this.usingAnalogInput = false;
   }
}
