package mezz.jei.library.recipes.collect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import mezz.jei.api.ingredients.IIngredientType;
import org.jetbrains.annotations.UnmodifiableView;
import org.jspecify.annotations.Nullable;

public class IngredientToRecipesMap<R> {
   private final IngredientUidIndex<ArrayList<R>> recipes = new IngredientUidIndex<>();

   public void addExact(R recipe, IIngredientType<?> ingredientType, Object uid) {
      this.recipes.computeExactIfAbsent(ingredientType, uid, ArrayList::new).add(recipe);
   }

   public void addGrouping(R recipe, IIngredientType<?> ingredientType, Object uid) {
      this.recipes.computeGroupingIfAbsent(ingredientType, uid, ArrayList::new).add(recipe);
   }

   public @UnmodifiableView List<R> get(IIngredientType<?> ingredientType, Object exactUid, Object groupingUid) {
      MatchBuckets<ArrayList<R>> buckets = this.recipes.get(ingredientType, exactUid, groupingUid);
      if (buckets.exact() == null) {
         return unmodifiable(buckets.grouping());
      } else {
         return buckets.grouping() == null
            ? Collections.unmodifiableList(buckets.exact())
            : Stream.concat(buckets.exact().stream(), buckets.grouping().stream()).distinct().toList();
      }
   }

   public void compact() {
      this.recipes.forEach((ingredientType, uid, buckets) -> {
         if (buckets.exact() != null) {
            buckets.exact().trimToSize();
         }

         if (buckets.grouping() != null) {
            buckets.grouping().trimToSize();
         }
      });
   }

   private static <R> List<R> unmodifiable(@Nullable ArrayList<R> recipes) {
      return recipes == null ? Collections.emptyList() : Collections.unmodifiableList(recipes);
   }
}
