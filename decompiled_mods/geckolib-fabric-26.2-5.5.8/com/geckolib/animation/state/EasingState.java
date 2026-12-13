package com.geckolib.animation.state;

import com.geckolib.animation.object.EasingType;
import com.geckolib.loading.math.MathValue;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;

public record EasingState(EasingType easingType, MathValue[] easingArgs, double delta, double fromValue, double toValue) {
   public double interpolate(ControllerState controllerState) {
      return this.easingType.apply(this, controllerState);
   }

   public @Nullable Double getFirstEasingArg(ControllerState controllerState) {
      return this.easingArgs.length == 0 ? null : this.easingArgs[0].get(controllerState);
   }

   @Override
   public String toString() {
      return "EasingType: "
         + this.easingType
         + " | EasingArgs: "
         + Arrays.toString(this.easingArgs)
         + " | Delta: "
         + this.delta
         + " | From: "
         + this.fromValue
         + " | To: "
         + this.toValue;
   }
}
