package mezz.jei.library.recipes.collect;

import org.jspecify.annotations.Nullable;

record MatchBuckets<V>(@Nullable V exact, @Nullable V grouping) {
   private static final MatchBuckets<?> EMPTY = new MatchBuckets(null, null);

   public static <V> MatchBuckets<V> empty() {
      return (MatchBuckets<V>)EMPTY;
   }

   public MatchBuckets<V> withExact(V exact) {
      return new MatchBuckets<>(exact, this.grouping);
   }

   public MatchBuckets<V> withGrouping(V grouping) {
      return new MatchBuckets<>(this.exact, grouping);
   }
}
