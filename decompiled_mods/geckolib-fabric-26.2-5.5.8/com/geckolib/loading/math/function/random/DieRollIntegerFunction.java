package com.geckolib.loading.math.function.random;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.loading.math.MathValue;
import com.geckolib.loading.math.function.MathFunction;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public final class DieRollIntegerFunction extends MathFunction {
   private final MathValue rolls;
   private final MathValue min;
   private final MathValue max;
   private final @Nullable MathValue seed;
   private final @Nullable Random random;

   public DieRollIntegerFunction(MathValue... values) {
      super(values);
      this.rolls = values[0];
      this.min = values[1];
      this.max = values[2];
      this.seed = values.length >= 4 ? values[3] : null;
      this.random = this.seed != null ? new Random() : null;
   }

   @Override
   public String getName() {
      return "math.die_roll_integer";
   }

   @Override
   public double compute(@Nullable ControllerState controllerState) {
      int rolls = (int)Math.floor(this.rolls.get(controllerState));
      int minValue = Mth.floor(this.min.get(controllerState));
      int maxValue = Mth.ceil(this.max.get(controllerState));
      int min = Math.min(minValue, maxValue);
      int max = Math.max(minValue, maxValue);
      int sum = 0;
      Random random;
      if (this.random != null && this.seed != null) {
         random = this.random;
         random.setSeed((long)this.seed.get(controllerState));
      } else {
         random = ThreadLocalRandom.current();
      }

      for (int i = 0; i < rolls; i++) {
         sum += min + random.nextInt(max + 1 - min);
      }

      return sum;
   }

   @Override
   public boolean isMutable(MathValue... values) {
      return values.length < 4 ? true : super.isMutable(values);
   }

   @Override
   public int getMinArgs() {
      return 3;
   }

   @Override
   public MathValue[] getArgs() {
      return this.seed != null ? new MathValue[]{this.rolls, this.min, this.max, this.seed} : new MathValue[]{this.rolls, this.min, this.max};
   }
}
