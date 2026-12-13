package com.geckolib.loading.math.function.generic;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public final class CosFunction extends MathFunction {
   private final MathValue value;

   public CosFunction(MathValue... values) {
      super(values);
      this.value = values[0];
   }

   @Override
   public String getName() {
      return "math.cos";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      return Mth.cos((float)this.value.get(controllerState) * (float) (Math.PI / 180.0));
   }

   @Override
   public int getMinArgs() {
      return 1;
   }

   @Override
   public MathValue[] getArgs() {
      return new MathValue[]{this.value};
   }
}
