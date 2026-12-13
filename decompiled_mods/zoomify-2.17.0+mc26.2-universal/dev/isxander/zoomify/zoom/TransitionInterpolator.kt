package dev.isxander.zoomify.zoom

import dev.isxander.zoomify.utils.TransitionType

public class TransitionInterpolator(transitionIn: () -> TransitionType, transitionOut: () -> TransitionType, timeIn: () -> Double, timeOut: () -> Double) : TimedInterpolator(
      timeIn, timeOut
   ) {
   public final val transitionIn: () -> TransitionType
   public final val transitionOut: () -> TransitionType
   private final var activeTransition: TransitionType
   private final var inactiveTransition: TransitionType
   private final var prevTargetInterpolation: Double
   private final var justSwappedTransition: Boolean

   init {
      this.transitionIn = transitionIn
      this.transitionOut = { 
         (`$transitionOut`() as TransitionType).opposite()
      }
      this.activeTransition = this.transitionIn() as TransitionType
      this.inactiveTransition = transitionOut() as TransitionType
   }

   public override fun tickInterpolation(targetInterpolation: Double, currentInterpolation: Double, tickDelta: Double): Double {
      var currentInterpolationMod: Double = currentInterpolation
      if (targetInterpolation > currentInterpolation) {
         this.activeTransition = this.transitionIn() as TransitionType
         this.inactiveTransition = this.transitionOut() as TransitionType
         if (this.prevTargetInterpolation < targetInterpolation && this.activeTransition.hasInverse()) {
            this.justSwappedTransition = true
            currentInterpolationMod = this.activeTransition.inverse(this.inactiveTransition.apply(currentInterpolation))
         }
      } else if (targetInterpolation < currentInterpolation) {
         this.activeTransition = this.transitionOut() as TransitionType
         this.inactiveTransition = this.transitionIn() as TransitionType
         if (this.prevTargetInterpolation > targetInterpolation && this.activeTransition.hasInverse()) {
            this.justSwappedTransition = true
            currentInterpolationMod = this.activeTransition.inverse(this.inactiveTransition.apply(currentInterpolation))
         }
      }

      this.prevTargetInterpolation = targetInterpolation
      return if (this.activeTransition === TransitionType.INSTANT)
         targetInterpolation
         else
         super.tickInterpolation(targetInterpolation, currentInterpolationMod, tickDelta)
      }

   public override fun modifyInterpolation(interpolation: Double): Double {
      return this.activeTransition.apply(interpolation)
   }

   public override fun modifyPrevInterpolation(interpolation: Double): Double {
      if (this.justSwappedTransition) {
         this.justSwappedTransition = false
         return this.activeTransition.inverse(this.inactiveTransition.apply(interpolation))
      } else {
         return interpolation
      }
   }

   public open val isSmooth: Boolean
      public open get() {
         return !this.justSwappedTransition && this.isSmooth && this.activeTransition != TransitionType.INSTANT
      }

}
