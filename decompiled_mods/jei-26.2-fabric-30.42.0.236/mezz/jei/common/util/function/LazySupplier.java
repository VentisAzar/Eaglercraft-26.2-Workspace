package mezz.jei.common.util.function;

import java.util.function.Supplier;
import org.jspecify.annotations.Nullable;

public class LazySupplier<T> implements Supplier<T> {
   private final Supplier<T> supplier;
   private @Nullable T cachedResult;

   public LazySupplier(Supplier<T> supplier) {
      this.supplier = supplier;
   }

   @Override
   public T get() {
      if (this.cachedResult == null) {
         this.cachedResult = this.supplier.get();
      }

      return this.cachedResult;
   }

   public void invalidate() {
      this.cachedResult = null;
   }
}
