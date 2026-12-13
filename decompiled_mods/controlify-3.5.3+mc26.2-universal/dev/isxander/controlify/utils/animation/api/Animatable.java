package dev.isxander.controlify.utils.animation.api;

import org.jetbrains.annotations.ApiStatus.Internal;

public sealed interface Animatable permits Animation, AnimationGroup, AnimationSequence {
   Animatable play();

   @Internal
   void tick(float tickDelta);

   void skipToEnd();

   void abort();

   boolean hasStarted();

   boolean isDone();

   boolean isPlaying();

   Animatable copy();
}
