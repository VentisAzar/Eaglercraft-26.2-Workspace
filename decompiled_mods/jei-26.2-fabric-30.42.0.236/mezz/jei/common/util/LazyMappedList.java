package mezz.jei.common.util;

import java.util.AbstractList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.RandomAccess;
import java.util.function.Function;

public final class LazyMappedList<T, R> extends AbstractList<R> implements RandomAccess {
   private final List<T> source;
   private final Function<T, R> mapper;
   private final int cacheSize;
   private final LinkedHashMap<Integer, R> cache = new LinkedHashMap<>(16, 0.75F, true);

   public LazyMappedList(List<T> source, Function<T, R> mapper, int cacheSize) {
      if (cacheSize <= 0) {
         throw new IllegalArgumentException("cacheSize must be positive");
      }

      this.source = source;
      this.mapper = mapper;
      this.cacheSize = cacheSize;
   }

   @Override
   public R get(int index) {
      Objects.checkIndex(index, this.source.size());
      R result = this.cache.get(index);
      if (result == null) {
         result = Objects.requireNonNull(this.mapper.apply(this.source.get(index)));
         this.cache.put(index, result);
         if (this.cache.size() > this.cacheSize) {
            this.cache.pollFirstEntry();
         }
      }

      return result;
   }

   @Override
   public int size() {
      return this.source.size();
   }
}
