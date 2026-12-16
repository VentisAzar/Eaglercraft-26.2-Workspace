package me.shedaniel.clothconfig2.impl;

import java.util.function.Function;

public interface EasingMethod {
   double apply(double var1);

   enum EasingMethodImpl implements EasingMethod {
      NONE(v -> 1.0),
      LINEAR(v -> v),
      EXPO(v -> v == 1.0 ? 1.0 : 1.0 * (-Math.pow(2.0, -10.0 * v) + 1.0)),
      QUAD(v -> {
         double var1 = v / 1.0;
         return -1.0 * var1 * (var1 - 2.0);
      }),
      QUART(v -> {
         if (v == 1.0) return 1.0;
         double var1 = v - 1.0;
         return -1.0 * (var1 * var1 * var1 * var1 - 1.0);
      }),
      SINE(v -> Math.sin(v * (Math.PI / 2))),
      CUBIC(v -> {
         double var1 = v - 1.0;
         return var1 * var1 * var1 + 1.0;
      }),
      QUINTIC(v -> {
         double var1 = v - 1.0;
         return var1 * var1 * var1 * var1 * var1 + 1.0;
      }),
      CIRC(v -> {
         double var1 = v - 1.0;
         return Math.sqrt(1.0 - var1 * var1);
      });

      private final Function<Double, Double> function;

      EasingMethodImpl(Function<Double, Double> function) {
         this.function = function;
      }

      @Override
      public double apply(double v) {
         return this.function.apply(v);
      }

      @Override
      public String toString() {
         return this.name();
      }
   }
}
