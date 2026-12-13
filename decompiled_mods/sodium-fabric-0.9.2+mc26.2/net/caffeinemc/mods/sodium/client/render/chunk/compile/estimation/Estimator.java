package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import java.util.Map;

public abstract class Estimator<TCategory, TPoint extends Estimator.DataPoint<TCategory>, TBatch extends Estimator.DataBatch<TPoint>, TInput, TOutput, TModel extends Estimator.Model<TInput, TOutput, TBatch>> {
   protected final Map<TCategory, TModel> models = this.createMap();
   protected final Map<TCategory, TBatch> batches = this.createMap();

   protected abstract TBatch createNewDataBatch();

   protected abstract TModel createNewModel();

   protected abstract <T> Map<TCategory, T> createMap();

   public void addData(TPoint data) {
      TCategory category = data.category();
      TBatch batch = this.batches.get(category);
      if (batch == null) {
         batch = this.createNewDataBatch();
         this.batches.put(category, batch);
      }

      batch.addDataPoint(data);
   }

   private TModel ensureModel(TCategory category) {
      TModel model = this.models.get(category);
      if (model == null) {
         model = this.createNewModel();
         this.models.put(category, model);
      }

      return model;
   }

   public void updateModels() {
      this.batches.forEach((category, aggregator) -> {
         this.ensureModel((TCategory)category).update((TBatch)aggregator);
         aggregator.reset();
      });
   }

   public TOutput predict(TCategory category, TInput input) {
      return this.ensureModel(category).predict(input);
   }

   public String toString(TCategory category) {
      TModel model = this.models.get(category);
      return model == null ? "-" : model.toString();
   }

   protected interface DataBatch<TBatchPoint> {
      void addDataPoint(TBatchPoint var1);

      void reset();
   }

   protected interface DataPoint<TPointCategory> {
      TPointCategory category();
   }

   protected interface Model<TModelInput, TModelOutput, TModelBatch> {
      void update(TModelBatch var1);

      TModelOutput predict(TModelInput var1);
   }
}
