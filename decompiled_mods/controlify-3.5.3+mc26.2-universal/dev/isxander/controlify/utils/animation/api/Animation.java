package dev.isxander.controlify.utils.animation.api;

import dev.isxander.controlify.utils.animation.impl.AnimationImpl;
import java.util.function.Consumer;

public non-sealed interface Animation extends Animatable {
   static Animation of() {
      return new AnimationImpl();
   }

   static Animation of(int durationTicks) {
      return of().duration(durationTicks);
   }

   Animation consumerI(Consumer<Integer> consumer, double start, double end);

   Animation consumerF(Consumer<Float> consumer, double start, double end);

   Animation consumerD(Consumer<Double> consumer, double start, double end);

   Animation deltaConsumerI(Consumer<Integer> consumer, double start, double end);

   Animation deltaConsumerF(Consumer<Float> consumer, double start, double end);

   Animation deltaConsumerD(Consumer<Double> consumer, double start, double end);

   Animation duration(int ticks);

   Animation easing(EasingFunction easing);

   Animation copy();

   Animation play();
}
