package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import java.util.Locale;
import net.caffeinemc.mods.sodium.client.util.MathUtil;

public abstract class Average1DEstimator<C>
   extends Estimator<C, Average1DEstimator.Value<C>, Average1DEstimator.ValueBatch<C>, Void, Long, Average1DEstimator.Average<C>> {
   private final double newDataRatio;
   private final long initialEstimate;

   public Average1DEstimator(double newDataRatio, long initialEstimate) {
      this.newDataRatio = newDataRatio;
      this.initialEstimate = initialEstimate;
   }

   protected Average1DEstimator.ValueBatch<C> createNewDataBatch() {
      return new Average1DEstimator.ValueBatch<>();
   }

   protected Average1DEstimator.Average<C> createNewModel() {
      return new Average1DEstimator.Average<>(this.newDataRatio, this.initialEstimate);
   }

   public Long predict(C category) {
      return (Long)super.predict(category, null);
   }

   protected static class Average<C> implements Estimator.Model<Void, Long, Average1DEstimator.ValueBatch<C>> {
      private final double newDataRatio;
      private boolean hasRealData = false;
      private double average;

      public Average(double newDataRatio, double initialValue) {
         this.average = initialValue;
         this.newDataRatio = newDataRatio;
      }

      public void update(Average1DEstimator.ValueBatch<C> batch) {
         if (batch.count > 0L) {
            if (this.hasRealData) {
               this.average = MathUtil.exponentialMovingAverage(this.average, batch.getAverage(), this.newDataRatio);
            } else {
               this.average = batch.getAverage();
               this.hasRealData = true;
            }
         }
      }

      public Long predict(Void input) {
         return (long)this.average;
      }

      @Override
      public String toString() {
         return String.format(Locale.US, "%.0f", this.average);
      }
   }

   public interface Value<PointCategory> extends Estimator.DataPoint<PointCategory> {
      long value();
   }

   protected static class ValueBatch<BatchCategory> implements Estimator.DataBatch<Average1DEstimator.Value<BatchCategory>> {
      private long valueSum;
      private long count;

      public void addDataPoint(Average1DEstimator.Value<BatchCategory> input) {
         this.valueSum = this.valueSum + input.value();
         this.count++;
      }

      @Override
      public void reset() {
         this.valueSum = 0L;
         this.count = 0L;
      }

      public double getAverage() {
         return (double)this.valueSum / this.count;
      }
   }
}
