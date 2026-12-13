package com.geckolib.loading.math.function.random;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import java.util.Random;
import org.jspecify.annotations.Nullable;

public final class RandomFunction extends MathFunction {
   private final MathValue valueA;
   private final @Nullable MathValue valueB;
   private final @Nullable MathValue seed;
   private final @Nullable Random random;

   public RandomFunction(MathValue... values) {
      super(values);
      this.valueA = values[0];
      this.valueB = values.length >= 2 ? values[1] : null;
      this.seed = values.length >= 3 ? values[2] : null;
      this.random = this.seed != null ? new Random() : null;
   }

   @Override
   public String getName() {
      return "math.random";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      double valueA = this.valueA.get(controllerState);
      double result;
      if (this.random != null && this.seed != null) {
         this.random.setSeed((long)this.seed.get(controllerState));
         result = this.random.nextDouble();
      } else {
         result = Math.random();
      }

      if (this.valueB != null) {
         double valueB = this.valueB.get(controllerState);
         double min = Math.min(valueA, valueB);
         double max = Math.max(valueA, valueB);
         result = min + result * (max - min);
      } else {
         result *= valueA;
      }

      return result;
   }

   @Override
   public boolean isMutable(MathValue... values) {
      return values.length < 3 ? true : super.isMutable(values);
   }

   @Override
   public int getMinArgs() {
      return 1;
   }

   @Override
   public MathValue[] getArgs() {
      if (this.seed != null) {
         return new MathValue[]{this.valueA, this.valueB, this.seed};
      } else {
         return this.valueB != null ? new MathValue[]{this.valueA, this.valueB} : new MathValue[]{this.valueA};
      }
   }
}
