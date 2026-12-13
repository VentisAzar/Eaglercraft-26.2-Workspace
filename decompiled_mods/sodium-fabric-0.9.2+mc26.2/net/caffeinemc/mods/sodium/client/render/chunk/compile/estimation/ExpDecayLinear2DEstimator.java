package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import it.unimi.dsi.fastutil.objects.ObjectListIterator;

public abstract class ExpDecayLinear2DEstimator<C>
   extends Abstract2DLinearEstimator<C, ExpDecayLinear2DEstimator.ClearingLinearRegressionBatch<C>, ExpDecayLinear2DEstimator.ExpDecayLinearFunction<C>> {
   private final double newDataRatio;
   private final int initialSampleTarget;
   private final int minBatchSize;

   public ExpDecayLinear2DEstimator(double newDataRatio, int initialSampleTarget, int minBatchSize, long initialOutput) {
      super(initialOutput);
      this.newDataRatio = newDataRatio;
      this.initialSampleTarget = initialSampleTarget;
      this.minBatchSize = minBatchSize;
   }

   protected ExpDecayLinear2DEstimator.ClearingLinearRegressionBatch<C> createNewDataBatch() {
      return new ExpDecayLinear2DEstimator.ClearingLinearRegressionBatch<>();
   }

   protected ExpDecayLinear2DEstimator.ExpDecayLinearFunction<C> createNewModel() {
      return new ExpDecayLinear2DEstimator.ExpDecayLinearFunction<>(this.newDataRatio, this.initialSampleTarget, this.minBatchSize, this.initialOutput);
   }

   protected static class ClearingLinearRegressionBatch<C> extends Abstract2DLinearEstimator.LinearRegressionBatch<C> {
      boolean deferredClear = false;

      @Override
      public void reset() {
         if (!this.deferredClear) {
            this.clear();
         }

         this.deferredClear = false;
      }

      private boolean checkUpdateDefer(int minBatchSize) {
         if (this.size() < minBatchSize) {
            this.deferredClear = true;
            return true;
         } else {
            return false;
         }
      }
   }

   protected static class ExpDecayLinearFunction<C>
      extends Abstract2DLinearEstimator.LinearFunction<C, ExpDecayLinear2DEstimator.ClearingLinearRegressionBatch<C>> {
      private final double newDataRatioInv;
      private final int initialSampleTarget;
      private final int minBatchSize;
      private double xMeanOld = 0.0;
      private double yMeanOld = 0.0;
      private double covarianceOld = 0.0;
      private double varianceOld = 0.0;

      public ExpDecayLinearFunction(double newDataRatio, int initialSampleTarget, int minBatchSize, long initialOutput) {
         super(initialOutput);
         this.newDataRatioInv = 1.0 / newDataRatio;
         this.initialSampleTarget = initialSampleTarget;
         this.minBatchSize = minBatchSize;
      }

      public void update(ExpDecayLinear2DEstimator.ClearingLinearRegressionBatch<C> batch) {
         if (!batch.isEmpty() && !batch.checkUpdateDefer(this.minBatchSize)) {
            int newDataSize = batch.size();
            int totalSamples = this.gatheredSamples + newDataSize;
            double oldDataWeight;
            double totalWeight;
            if (totalSamples <= this.initialSampleTarget) {
               totalWeight = totalSamples;
               oldDataWeight = this.gatheredSamples;
               this.gatheredSamples = totalSamples;
            } else {
               oldDataWeight = newDataSize * this.newDataRatioInv - newDataSize;
               totalWeight = oldDataWeight + newDataSize;
            }

            double totalWeightInv = 1.0 / totalWeight;
            long xSum = 0L;
            long ySum = 0L;
            ObjectListIterator xMean = batch.iterator();

            while (xMean.hasNext()) {
               Abstract2DLinearEstimator.DataPair<C> data = (Abstract2DLinearEstimator.DataPair<C>)xMean.next();
               xSum += data.x();
               ySum += data.y();
            }

            double xMeanx = (this.xMeanOld * oldDataWeight + xSum) * totalWeightInv;
            double yMean = (this.yMeanOld * oldDataWeight + ySum) * totalWeightInv;
            double covarianceSum = 0.0;
            double varianceSum = 0.0;
            ObjectListIterator var22 = batch.iterator();

            while (var22.hasNext()) {
               Abstract2DLinearEstimator.DataPair<C> data = (Abstract2DLinearEstimator.DataPair<C>)var22.next();
               double xDelta = data.x() - xMeanx;
               double yDelta = data.y() - yMean;
               covarianceSum += xDelta * yDelta;
               varianceSum += xDelta * xDelta;
            }

            if (!(Math.abs(varianceSum) <= Double.MIN_NORMAL)) {
               covarianceSum += this.covarianceOld * oldDataWeight;
               varianceSum += this.varianceOld * oldDataWeight;
               this.slope = Math.max(0.0, covarianceSum / varianceSum);
               this.yIntercept = yMean - this.slope * xMeanx;
               this.xMeanOld = xMeanx;
               this.yMeanOld = yMean;
               this.covarianceOld = covarianceSum * totalWeightInv;
               this.varianceOld = varianceSum * totalWeightInv;
            }
         }
      }
   }
}
