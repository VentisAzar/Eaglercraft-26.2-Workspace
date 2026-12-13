package com.geckolib.loading.math.function.limit;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public final class ClampFunction extends MathFunction {
   private final MathValue value;
   private final MathValue min;
   private final MathValue max;

   public ClampFunction(MathValue... values) {
      super(values);
      this.value = values[0];
      this.min = values[1];
      this.max = values[2];
   }

   @Override
   public String getName() {
      return "math.clamp";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      return Mth.clamp(this.value.get(controllerState), this.min.get(controllerState), this.max.get(controllerState));
   }

   @Override
   public int getMinArgs() {
      return 3;
   }

   @Override
   public MathValue[] getArgs() {
      return new MathValue[]{this.value, this.min, this.max};
   }
}
