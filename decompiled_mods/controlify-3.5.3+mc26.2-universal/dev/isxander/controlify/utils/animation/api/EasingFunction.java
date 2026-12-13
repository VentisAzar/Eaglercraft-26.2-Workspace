package dev.isxander.controlify.utils.animation.api;

import net.minecraft.util.Mth;

public interface EasingFunction {
   EasingFunction LINEAR = t -> t;
   EasingFunction EASE_IN_SIN = t -> 1.0F - Mth.cos(t * (float) Math.PI / 2.0F);
   EasingFunction EASE_OUT_SIN = t -> Mth.sin(t * (float) Math.PI / 2.0F);
   EasingFunction EASE_IN_OUT_SIN = t -> -(Mth.cos((float) Math.PI * t) - 1.0F) / 2.0F;
   EasingFunction EASE_IN_QUAD = t -> t * t;
   EasingFunction EASE_OUT_QUAD = t -> 1.0F - (1.0F - t) * (1.0F - t);
   EasingFunction EASE_IN_OUT_QUAD = t -> t < 0.5 ? 2.0F * t * t : 1.0F - (float)Math.pow(-2.0F * t + 2.0F, 2.0) / 2.0F;
   EasingFunction EASE_IN_CUBIC = t -> t * t * t;
   EasingFunction EASE_OUT_CUBIC = t -> 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
   EasingFunction EASE_IN_OUT_CUBIC = t -> t < 0.5 ? 4.0F * t * t * t : 1.0F - (float)Math.pow(-2.0F * t + 2.0F, 3.0) / 2.0F;
   EasingFunction EASE_IN_QUART = t -> t * t * t * t;
   EasingFunction EASE_OUT_QUART = t -> 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t) * (1.0F - t);
   EasingFunction EASE_IN_OUT_QUART = t -> t < 0.5 ? 8.0F * t * t * t * t : 1.0F - (float)Math.pow(-2.0F * t + 2.0F, 4.0) / 2.0F;
   EasingFunction EASE_IN_QUINT = t -> t * t * t * t * t;
   EasingFunction EASE_OUT_QUINT = t -> 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t) * (1.0F - t) * (1.0F - t);
   EasingFunction EASE_IN_OUT_QUINT = t -> t < 0.5 ? 16.0F * t * t * t * t * t : 1.0F - (float)Math.pow(-2.0F * t + 2.0F, 5.0) / 2.0F;
   EasingFunction EASE_IN_EXPO = t -> t == 0.0F ? 0.0F : (float)Math.pow(2.0, 10.0F * t - 10.0F);
   EasingFunction EASE_OUT_EXPO = t -> t == 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, -10.0F * t);
   EasingFunction EASE_IN_OUT_EXPO = t -> t == 0.0F
      ? 0.0F
      : (t == 1.0F ? 1.0F : (t < 0.5 ? (float)Math.pow(2.0, 20.0F * t - 10.0F) / 2.0F : (2.0F - (float)Math.pow(2.0, -20.0F * t + 10.0F)) / 2.0F));
   EasingFunction EASE_IN_CIRC = t -> 1.0F - (float)Math.sqrt(1.0 - Math.pow(t, 2.0));
   EasingFunction EASE_OUT_CIRC = t -> (float)Math.sqrt(1.0 - Math.pow(t - 1.0F, 2.0));
   EasingFunction EASE_IN_OUT_CIRC = t -> t < 0.5
      ? (1.0F - (float)Math.sqrt(1.0 - Math.pow(2.0F * t, 2.0))) / 2.0F
      : ((float)Math.sqrt(1.0 - Math.pow(-2.0F * t + 2.0F, 2.0)) + 1.0F) / 2.0F;
   EasingFunction EASE_IN_BACK = t -> (float)(t * t * (2.70158 * t - 1.70158));
   EasingFunction EASE_OUT_BACK = t -> 1.0F - (float)((1.0F - t) * (1.0F - t) * (-2.70158 * (1.0F - t) - 1.70158));
   EasingFunction EASE_IN_OUT_BACK = t -> t < 0.5
      ? (float)(2.0F * t * t * (3.5949095 * t - 2.5949095))
      : 1.0F - (float)((2.0F - 2.0F * t) * (2.0F - 2.0F * t) * (3.5949095 * (2.0F - 2.0F * t) - 2.5949095)) / 2.0F;
   EasingFunction EASE_IN_ELASTIC = t -> t == 0.0F
      ? 0.0F
      : (t == 1.0F ? 1.0F : -((float)Math.pow(2.0, 10.0F * t - 10.0F)) * (float)Math.sin((t * 10.0F - 10.75) * (Math.PI * 2) / 3.0));
   EasingFunction EASE_OUT_ELASTIC = t -> t == 0.0F
      ? 0.0F
      : (t == 1.0F ? 1.0F : (float)Math.pow(2.0, -10.0F * t) * (float)Math.sin((t * 10.0F - 0.75) * (Math.PI * 2) / 3.0) + 1.0F);
   EasingFunction EASE_IN_OUT_ELASTIC = t -> t == 0.0F
      ? 0.0F
      : (
         t == 1.0F
            ? 1.0F
            : (
               t < 0.5
                  ? -((float)Math.pow(2.0, 20.0F * t - 10.0F)) * (float)Math.sin((20.0F * t - 11.125) * (Math.PI * 2) / 4.5) / 2.0F
                  : (float)Math.pow(2.0, -20.0F * t + 10.0F) * (float)Math.sin((20.0F * t - 11.125) * (Math.PI * 2) / 4.5) / 2.0F + 1.0F
            )
      );
   EasingFunction EASE_OUT_BOUNCE = t -> {
      if (t < 0.36363636363636365) {
         return 7.5625F * t * t;
      } else if (t < 0.7272727272727273) {
         float var3;
         return 7.5625F * (var3 = t - 0.54545456F) * var3 + 0.75F;
      } else {
         float var1;
         float var2;
         return t < 0.9090909090909091 ? 7.5625F * (var1 = t - 0.8181818F) * var1 + 0.9375F : 7.5625F * (var2 = t - 0.95454544F) * var2 + 0.984375F;
      }
   };
   EasingFunction EASE_IN_BOUNCE = t -> 1.0F - EASE_OUT_BOUNCE.ease(1.0F - t);
   EasingFunction EASE_IN_OUT_BOUNCE = t -> t < 0.5
      ? (1.0F - EASE_OUT_BOUNCE.ease(1.0F - 2.0F * t)) / 2.0F
      : (1.0F + EASE_OUT_BOUNCE.ease(2.0F * t - 1.0F)) / 2.0F;

   float ease(float t);
}
