package mezz.jei.library.recipes.collect;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import mezz.jei.api.ingredients.IIngredientType;

final class IngredientUidIndex<V> {
   private final Map<IIngredientType<?>, Map<Object, MatchBuckets<V>>> rows = new HashMap<>();

   public MatchBuckets<V> get(IIngredientType<?> ingredientType, Object uid) {
      Map<Object, MatchBuckets<V>> row = this.rows.get(ingredientType);
      return row == null ? MatchBuckets.empty() : row.getOrDefault(uid, MatchBuckets.empty());
   }

   public MatchBuckets<V> get(IIngredientType<?> ingredientType, Object exactUid, Object groupingUid) {
      Map<Object, MatchBuckets<V>> row = this.rows.get(ingredientType);
      if (row == null) {
         return MatchBuckets.empty();
      }

      MatchBuckets<V> exactBuckets = row.getOrDefault(exactUid, MatchBuckets.empty());
      if (Objects.equals(exactUid, groupingUid)) {
         return exactBuckets;
      }

      MatchBuckets<V> groupingBuckets = row.getOrDefault(groupingUid, MatchBuckets.empty());
      return new MatchBuckets<>(exactBuckets.exact(), groupingBuckets.grouping());
   }

   public V computeExactIfAbsent(IIngredientType<?> ingredientType, Object uid, Supplier<V> valueSupplier) {
      Map<Object, MatchBuckets<V>> row = this.getOrCreateRow(ingredientType);
      MatchBuckets<V> buckets = row.getOrDefault(uid, MatchBuckets.empty());
      V value = buckets.exact();
      if (value == null) {
         value = valueSupplier.get();
         row.put(uid, buckets.withExact(value));
      }

      return value;
   }

   public V computeGroupingIfAbsent(IIngredientType<?> ingredientType, Object uid, Supplier<V> valueSupplier) {
      Map<Object, MatchBuckets<V>> row = this.getOrCreateRow(ingredientType);
      MatchBuckets<V> buckets = row.getOrDefault(uid, MatchBuckets.empty());
      V value = buckets.grouping();
      if (value == null) {
         value = valueSupplier.get();
         row.put(uid, buckets.withGrouping(value));
      }

      return value;
   }

   public void forEach(IngredientUidIndex.EntryConsumer<V> consumer) {
      this.rows
         .forEach((ingredientType, row) -> row.forEach((uid, buckets) -> consumer.accept((IIngredientType<?>)ingredientType, uid, (MatchBuckets<V>)buckets)));
   }

   private Map<Object, MatchBuckets<V>> getOrCreateRow(IIngredientType<?> ingredientType) {
      return this.rows.computeIfAbsent(ingredientType, type -> new Object2ObjectOpenHashMap());
   }

   @FunctionalInterface
   public interface EntryConsumer<V> {
      void accept(IIngredientType<?> var1, Object var2, MatchBuckets<V> var3);
   }
}
