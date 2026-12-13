package dev.isxander.controlify.controller.gyro;

public class GyroCalibrator {
   private static final float EMA_ALPHA = 0.001F;
   private static final float STATIONARY_THRESHOLD = 0.02F;
   private static final int MIN_STATIONARY_SAMPLES = 10;
   private final GyroState biasEstimate = new GyroState(0.0F, 0.0F, 0.0F);
   private int stationarySampleCount = 0;

   public void update(GyroStateC rawGyroState) {
      boolean isStationary = this.isStationary(rawGyroState);
      if (isStationary) {
         this.stationarySampleCount++;
         if (this.stationarySampleCount >= 10) {
            this.biasEstimate.x = 0.999F * this.biasEstimate.x + 0.001F * rawGyroState.pitch();
            this.biasEstimate.y = 0.999F * this.biasEstimate.y + 0.001F * rawGyroState.yaw();
            this.biasEstimate.z = 0.999F * this.biasEstimate.z + 0.001F * rawGyroState.roll();
         }
      } else {
         this.stationarySampleCount = 0;
      }
   }

   public GyroState applyCalibration(GyroStateC rawGyroState) {
      return new GyroState(
         rawGyroState.pitch() - this.biasEstimate.pitch(), rawGyroState.yaw() - this.biasEstimate.yaw(), rawGyroState.roll() - this.biasEstimate.roll()
      );
   }

   private boolean isStationary(GyroStateC state) {
      return Math.abs(state.pitch()) < 0.02F && Math.abs(state.yaw()) < 0.02F && Math.abs(state.roll()) < 0.02F;
   }

   public GyroStateC getCurrentBias() {
      return new GyroState(this.biasEstimate);
   }

   public void setBias(GyroStateC bias) {
      this.biasEstimate.set(bias.pitch(), bias.yaw(), bias.roll());
      this.stationarySampleCount = 0;
   }

   public void reset() {
      this.biasEstimate.set(0.0F, 0.0F, 0.0F);
      this.stationarySampleCount = 0;
   }
}
