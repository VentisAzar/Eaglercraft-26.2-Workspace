package com.geckolib.animation.object;

import com.geckolib.animation.state.ControllerState;
import com.geckolib.animation.state.EasingState;
import com.geckolib.cache.animation.Keyframe;
import com.geckolib.loading.math.MathParser;
import com.geckolib.loading.math.MathValue;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface EasingType {
   Map<String, EasingType> EASING_TYPES = new ConcurrentHashMap<>(64);
   EasingType LINEAR = register("linear", registerSimple("none", EasingType::linear));
   EasingType STEP = register("step", EasingType::step);
   EasingType EASE_IN_SINE = registerSimple("easeinsine", EasingType::sine);
   EasingType EASE_OUT_SINE = registerSimple("easeoutsine", easeOut(EasingType::sine));
   EasingType EASE_IN_OUT_SINE = registerSimple("easeinoutsine", easeInOut(EasingType::sine));
   EasingType EASE_IN_QUAD = registerSimple("easeinquad", EasingType::quadratic);
   EasingType EASE_OUT_QUAD = registerSimple("easeoutquad", easeOut(EasingType::quadratic));
   EasingType EASE_IN_OUT_QUAD = registerSimple("easeinoutquad", easeInOut(EasingType::quadratic));
   EasingType EASE_IN_CUBIC = registerSimple("easeincubic", EasingType::cubic);
   EasingType EASE_OUT_CUBIC = registerSimple("easeoutcubic", easeOut(EasingType::cubic));
   EasingType EASE_IN_OUT_CUBIC = registerSimple("easeinoutcubic", easeInOut(EasingType::cubic));
   EasingType EASE_IN_QUART = registerSimple("easeinquart", pow(4.0));
   EasingType EASE_OUT_QUART = registerSimple("easeoutquart", easeOut(pow(4.0)));
   EasingType EASE_IN_OUT_QUART = registerSimple("easeinoutquart", easeInOut(pow(4.0)));
   EasingType EASE_IN_QUINT = registerSimple("easeinquint", pow(5.0));
   EasingType EASE_OUT_QUINT = registerSimple("easeoutquint", easeOut(pow(5.0)));
   EasingType EASE_IN_OUT_QUINT = registerSimple("easeinoutquint", easeInOut(pow(5.0)));
   EasingType EASE_IN_EXPO = registerSimple("easeinexpo", EasingType::exp);
   EasingType EASE_OUT_EXPO = registerSimple("easeoutexpo", easeOut(EasingType::exp));
   EasingType EASE_IN_OUT_EXPO = registerSimple("easeinoutexpo", easeInOut(EasingType::exp));
   EasingType EASE_IN_CIRC = registerSimple("easeincirc", EasingType::circle);
   EasingType EASE_OUT_CIRC = registerSimple("easeoutcirc", easeOut(EasingType::circle));
   EasingType EASE_IN_OUT_CIRC = registerSimple("easeinoutcirc", easeInOut(EasingType::circle));
   EasingType EASE_IN_BACK = register("easeinback", EasingType::back);
   EasingType EASE_OUT_BACK = register("easeoutback", arg -> easeOut(back(arg)));
   EasingType EASE_IN_OUT_BACK = register("easeinoutback", arg -> easeInOut(back(arg)));
   EasingType EASE_IN_ELASTIC = register("easeinelastic", EasingType::elastic);
   EasingType EASE_OUT_ELASTIC = register("easeoutelastic", arg -> easeOut(elastic(arg)));
   EasingType EASE_IN_OUT_ELASTIC = register("easeinoutelastic", arg -> easeInOut(elastic(arg)));
   EasingType EASE_IN_BOUNCE = register("easeinbounce", EasingType::bounce);
   EasingType EASE_OUT_BOUNCE = register("easeoutbounce", arg -> easeOut(bounce(arg)));
   EasingType EASE_IN_OUT_BOUNCE = register("easeinoutbounce", arg -> easeInOut(bounce(arg)));
   EasingType.CatmullRomEasing CATMULLROM = register("catmullrom", new EasingType.CatmullRomEasing());

   Double2DoubleFunction buildTransformer(@Nullable Double var1);

   default double apply(EasingState easingState, ControllerState controllerState) {
      return easingState.delta() >= 1.0
         ? easingState.toValue()
         : Mth.lerp(
            (Double)this.buildTransformer(easingState.getFirstEasingArg(controllerState)).apply(easingState.delta()),
            easingState.fromValue(),
            easingState.toValue()
         );
   }

   default void modifyKeyframes(Keyframe[] keyframes, int currentFrameIndex, MathParser mathParser) {
   }

   static <T extends EasingType> T register(String name, T easingType) {
      EASING_TYPES.putIfAbsent(name, easingType);
      return easingType;
   }

   static EasingType registerSimple(String name, Double2DoubleFunction function) {
      return register(name, var1x -> function);
   }

   static EasingType fromString(String name) {
      return EASING_TYPES.getOrDefault(name.toLowerCase(Locale.ROOT), LINEAR);
   }

   static Double2DoubleFunction linear(Double2DoubleFunction function) {
      return function;
   }

   static double catmullRom(double n) {
      return 0.5 * (2.0 * (n + 1.0) + 2.0 + (2.0 * n - 5.0 * (n + 1.0) + 4.0 * (n + 2.0) - (n + 3.0)) + (3.0 * (n + 1.0) - n - 3.0 * (n + 2.0) + (n + 3.0)));
   }

   static Double2DoubleFunction easeOut(Double2DoubleFunction function) {
      return time -> 1.0 - (Double)function.apply(1.0 - time);
   }

   static Double2DoubleFunction easeInOut(Double2DoubleFunction function) {
      return time -> time < 0.5 ? (Double)function.apply(time * 2.0) / 2.0 : 1.0 - (Double)function.apply((1.0 - time) * 2.0) / 2.0;
   }

   static Double2DoubleFunction stepPositive(Double2DoubleFunction function) {
      return n -> n > 0.0 ? 1.0 : 0.0;
   }

   static Double2DoubleFunction stepNonNegative(Double2DoubleFunction function) {
      return n -> n >= 0.0 ? 1.0 : 0.0;
   }

   static double linear(double n) {
      return n;
   }

   static double quadratic(double n) {
      return n * n;
   }

   static double cubic(double n) {
      return n * n * n;
   }

   static double sine(double n) {
      return 1.0 - Math.cos(n * Math.PI / 2.0);
   }

   static double circle(double n) {
      return 1.0 - Math.sqrt(1.0 - n * n);
   }

   static double exp(double n) {
      return Math.pow(2.0, 10.0 * (n - 1.0));
   }

   static Double2DoubleFunction elastic(@Nullable Double n) {
      double n2 = n == null ? 1.0 : n;
      return t -> 1.0 - Math.pow(Math.cos(t * Math.PI / 2.0), 3.0) * Math.cos(t * n2 * Math.PI);
   }

   static Double2DoubleFunction bounce(@Nullable Double n) {
      double n2 = n == null ? 0.5 : n;
      Double2DoubleFunction one = x -> 7.5625 * x * x;
      Double2DoubleFunction two = x -> 30.25 * n2 * Math.pow(x - 0.54545456F, 2.0) + 1.0 - n2;
      Double2DoubleFunction three = x -> 121.0 * n2 * n2 * Math.pow(x - 0.8181818F, 2.0) + 1.0 - n2 * n2;
      Double2DoubleFunction four = x -> 484.0 * n2 * n2 * n2 * Math.pow(x - 0.95454544F, 2.0) + 1.0 - n2 * n2 * n2;
      return t -> Math.min(Math.min((Double)one.apply(t), (Double)two.apply(t)), Math.min((Double)three.apply(t), (Double)four.apply(t)));
   }

   static Double2DoubleFunction back(@Nullable Double n) {
      double n2 = n == null ? 1.70158 : n * 1.70158;
      return t -> t * t * ((n2 + 1.0) * t - n2);
   }

   static Double2DoubleFunction pow(double n) {
      return t -> Math.pow(t, n);
   }

   static Double2DoubleFunction step(@Nullable Double n) {
      double n2 = n == null ? 2.0 : n;
      if (n2 < 2.0) {
         throw new IllegalArgumentException("Steps must be >= 2, got: " + n2);
      }

      int steps = (int)n2;
      return t -> {
         double result = 0.0;
         if (t < 0.0) {
            return result;
         }

         double stepLength = 1.0 / steps;
         if (t > (result = (steps - 1) * stepLength)) {
            return result;
         }

         int leftBorderIndex = 0;
         int rightBorderIndex = steps - 1;

         while (rightBorderIndex - leftBorderIndex != 1) {
            int testIndex = leftBorderIndex + (rightBorderIndex - leftBorderIndex) / 2;
            if (t >= testIndex * stepLength) {
               leftBorderIndex = testIndex;
            } else {
               rightBorderIndex = testIndex;
            }
         }

         return leftBorderIndex * stepLength;
      };
   }

   class CatmullRomEasing implements EasingType {
      public static double getPointOnSpline(double delta, double p0, double p1, double p2, double p3) {
         return 0.5
            * (2.0 * p1 + (p2 - p0) * delta + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * delta * delta + (3.0 * p1 - p0 - 3.0 * p2 + p3) * delta * delta * delta);
      }

      @Override
      public void modifyKeyframes(Keyframe[] keyframes, int currentFrameIndex, MathParser mathParser) {
         Keyframe currentFrame = keyframes[currentFrameIndex];
         keyframes[currentFrameIndex] = new Keyframe(
            currentFrame.startTime(),
            currentFrame.length(),
            currentFrame.startValue(),
            currentFrame.endValue(),
            currentFrame.easingType(),
            ObjectArrayList.of(
               new MathValue[]{
                  currentFrameIndex < 2 ? currentFrame.startValue() : keyframes[currentFrameIndex - 2].endValue(),
                  currentFrameIndex + 1 >= keyframes.length ? currentFrame.endValue() : keyframes[currentFrameIndex + 1].endValue()
               }
            )
         );
      }

      @Override
      public Double2DoubleFunction buildTransformer(@Nullable Double easingArg) {
         return EasingType.easeInOut(EasingType::catmullRom);
      }

      @Override
      public double apply(EasingState easingState, ControllerState controllerState) {
         if (easingState.delta() >= 1.0) {
            return easingState.toValue();
         }

         MathValue[] easingArgs = easingState.easingArgs();
         return easingArgs.length < 2
            ? Mth.lerp(
               (Double)this.buildTransformer(easingState.getFirstEasingArg(controllerState)).apply(easingState.delta()),
               easingState.fromValue(),
               easingState.toValue()
            )
            : getPointOnSpline(
               easingState.delta(), easingArgs[0].get(controllerState), easingState.fromValue(), easingState.toValue(), easingArgs[1].get(controllerState)
            );
      }
   }
}
