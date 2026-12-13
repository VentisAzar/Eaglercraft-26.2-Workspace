package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Locale;

public abstract class Abstract2DLinearEstimator<C, TBatch extends Estimator.DataBatch<Abstract2DLinearEstimator.DataPair<C>>, TModel extends Abstract2DLinearEstimator.LinearFunction<C, TBatch>>
   extends Estimator<C, Abstract2DLinearEstimator.DataPair<C>, TBatch, Long, Long, TModel> {
   protected final long initialOutput;

   public Abstract2DLinearEstimator(long initialOutput) {
      this.initialOutput = initialOutput;
   }

   public interface DataPair<C> extends Estimator.DataPoint<C> {
      long x();

      long y();
   }

   protected abstract static class LinearFunction<C, TBatch extends Estimator.DataBatch<Abstract2DLinearEstimator.DataPair<C>>>
      implements Estimator.Model<Long, Long, TBatch> {
      protected final long initialOutput;
      protected double yIntercept;
      protected double slope;
      protected int gatheredSamples = 0;

      public LinearFunction(long initialOutput) {
         this.initialOutput = initialOutput;
      }

      public Long predict(Long input) {
         return this.gatheredSamples == 0 ? this.initialOutput : (long)(this.yIntercept + this.slope * input.longValue());
      }

      @Override
      public String toString() {
         return String.format(Locale.US, "s=%.2f,y=%.0f", this.slope, this.yIntercept);
      }
   }

   protected abstract static class LinearRegressionBatch<C>
      extends ObjectArrayList<Abstract2DLinearEstimator.DataPair<C>>
      implements Estimator.DataBatch<Abstract2DLinearEstimator.DataPair<C>> {
      public void addDataPoint(Abstract2DLinearEstimator.DataPair<C> input) {
         this.add(input);
      }
   }
}
