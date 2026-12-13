package mezz.jei.common.util.function;

import java.util.function.Function;
import org.jspecify.annotations.Nullable;

public class CachedFunction<T, R> implements Function<T, R> {
   private final Function<T, R> function;
   private @Nullable T previousValue;
   private @Nullable R cachedResult;

   public CachedFunction(Function<T, R> function) {
      this.function = function;
   }

   @Override
   public R apply(T currentValue) {
      if (currentValue.equals(this.previousValue)) {
         assert this.cachedResult != null;
         return this.cachedResult;
      } else {
         this.cachedResult = this.function.apply(currentValue);
         this.previousValue = currentValue;
         return this.cachedResult;
      }
   }
}
