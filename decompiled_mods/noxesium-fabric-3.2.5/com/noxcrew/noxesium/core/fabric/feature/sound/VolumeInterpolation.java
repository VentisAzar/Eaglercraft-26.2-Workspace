package com.noxcrew.noxesium.core.fabric.feature.sound;

public class VolumeInterpolation {
   private final float startingVolume;
   private final float volumeRange;
   private final float totalTicks;
   private float ticks;

   public VolumeInterpolation(float startingVolume, float endingVolume, int ticks) {
      this.startingVolume = startingVolume;
      this.volumeRange = endingVolume - startingVolume;
      this.totalTicks = ticks;
      this.ticks = ticks;
   }

   public Float tick() {
      this.ticks--;
      return this.ticks < 0.0F ? null : (1.0F - this.ticks / this.totalTicks) * this.volumeRange + this.startingVolume;
   }
}
