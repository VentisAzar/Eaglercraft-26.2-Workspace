package dev.isxander.zoomify.zoom

import kotlin.math.MathKt
import net.minecraft.util.Mth

public class ZoomHelper(initialInterpolator: Interpolator,
   scrollInterpolator: Interpolator,
   initialZoom: () -> Int,
   zoomPerStep: () -> Int,
   maxScrollTiers: () -> Int
) {
   private final val initialInterpolator: Interpolator
   private final val scrollInterpolator: Interpolator
   private final val initialZoom: () -> Int
   private final val zoomPerStep: () -> Int
   public final val maxScrollTiers: () -> Int
   private final var prevInitialInterpolation: Double
   private final var initialInterpolation: Double
   private final var zoomingLastTick: Boolean
   private final var prevScrollInterpolation: Double
   private final var scrollInterpolation: Double
   private final var lastScrollTier: Int
   private final var resetting: Boolean
   private final var resetMultiplier: Double

   init {
      this.initialInterpolator = initialInterpolator
      this.scrollInterpolator = scrollInterpolator
      this.initialZoom = initialZoom
      this.zoomPerStep = zoomPerStep
      this.maxScrollTiers = maxScrollTiers
   }

   public final val minScrollTiers: Int
      public final get() {
         val stepMultiplier: Double = (this.zoomPerStep() as java.lang.Number).doubleValue() / 100.0
         return if (stepMultiplier <= 1.0)
            0
            else
            -RangesKt.coerceIn(
               (int)Math.ceil(MathKt.log((double)(this.initialZoom() as java.lang.Number).intValue(), stepMultiplier)),
               0,
               (this.maxScrollTiers() as java.lang.Number).intValue()
            )
         }


   public fun tick(zooming: Boolean, scrollTiers: Int, lastFrameDuration: Double = 0.05) {
      this.tickInitial(zooming, lastFrameDuration)
      this.tickScroll(scrollTiers, lastFrameDuration)
   }

   private fun tickInitial(zooming: Boolean, lastFrameDuration: Double) {
      if (zooming && !this.zoomingLastTick) {
         this.resetting = false
      }

      val targetZoom: Double = if (zooming) 1.0 else 0.0
      this.prevInitialInterpolation = this.initialInterpolation
      this.initialInterpolation = this.initialInterpolator.tickInterpolation(targetZoom, this.initialInterpolation, lastFrameDuration)
      this.prevInitialInterpolation = this.initialInterpolator.modifyPrevInterpolation(this.prevInitialInterpolation)
      if (!this.initialInterpolator.isSmooth) {
         this.prevInitialInterpolation = this.initialInterpolation
      }

      this.zoomingLastTick = zooming
   }

   private fun tickScroll(scrollTiers: Int, lastFrameDuration: Double) {
      if (Math.abs(scrollTiers) > Math.abs(this.lastScrollTier)) {
         this.resetting = false
      }

      val targetZoom: Double = if ((this.maxScrollTiers() as java.lang.Number).intValue() > 0)
         scrollTiers / (this.maxScrollTiers() as java.lang.Number).doubleValue()
         else
         0.0
         this.prevScrollInterpolation = this.scrollInterpolation
      this.scrollInterpolation = this.scrollInterpolator.tickInterpolation(targetZoom, this.scrollInterpolation, lastFrameDuration)
      this.prevScrollInterpolation = this.scrollInterpolator.modifyPrevInterpolation(this.prevScrollInterpolation)
      if (!this.initialInterpolator.isSmooth) {
         this.prevInitialInterpolation = this.initialInterpolation
      }

      this.lastScrollTier = scrollTiers
   }

   public fun getZoomDivisor(tickDelta: Float = 1.0F): Double {
      val baseDivisor: Double = 1 / this.getInitialZoomMultiplier(tickDelta)
      val scrollT: Double = if (this.resetting)
         0.0
         else
         (
            if (this.scrollInterpolator.isSmooth)
               this.scrollInterpolator.modifyInterpolation(Mth.lerp((double)tickDelta, this.prevScrollInterpolation, this.scrollInterpolation))
               else
               this.scrollInterpolation
         )
         val var17: Double = RangesKt.coerceIn(
         baseDivisor
            * Math.pow((this.zoomPerStep() as java.lang.Number).doubleValue() / 100.0, scrollT * (double)(this.maxScrollTiers() as java.lang.Number).intValue()),
         1.0,
         500.0
      )
      if (this.initialInterpolation == 0.0 && this.scrollInterpolation == 0.0) {
         this.resetting = false
      }

      if (!this.resetting) {
         this.resetMultiplier = 1 / var17
      }

      return var17
   }

   private fun getInitialZoomMultiplier(tickDelta: Float): Double {
      return Mth.lerp(
         if (this.initialInterpolator.isSmooth)
            this.initialInterpolator.modifyInterpolation(Mth.lerp((double)tickDelta, this.prevInitialInterpolation, this.initialInterpolation))
            else
            this.initialInterpolation,
         1.0,
         if (!this.resetting) (double)1 / (double)(this.initialZoom() as java.lang.Number).intValue() else this.resetMultiplier
      )
   }

   public fun reset() {
      if (!this.resetting && this.scrollInterpolation != 0.0) {
         this.resetting = true
         this.scrollInterpolation = 0.0
         this.prevScrollInterpolation = 0.0
      }
   }

   public fun setToZero(initial: Boolean = true, scroll: Boolean = true) {
      if (initial) {
         this.initialInterpolation = 0.0
         this.prevInitialInterpolation = 0.0
         this.zoomingLastTick = false
      }

      if (scroll) {
         this.scrollInterpolation = 0.0
         this.prevScrollInterpolation = 0.0
         this.lastScrollTier = 0
      }

      this.resetting = false
   }

   public fun skipInitial() {
      this.initialInterpolation = 1.0
      this.prevInitialInterpolation = 1.0
   }
}
