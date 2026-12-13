package io.reactivex.rxjava3.disposables;

import io.reactivex.rxjava3.annotations.NonNull;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

abstract class ReferenceDisposable<T> extends AtomicReference<T> implements Disposable {
   private static final long serialVersionUID = 6537757548749041217L;

   ReferenceDisposable(T value) {
      super(Objects.requireNonNull(value, "value is null"));
   }

   protected abstract void onDisposed(@NonNull T value);

   @Override
   public final void dispose() {
      T value = this.get();
      if (value != null) {
         value = this.getAndSet(null);
         if (value != null) {
            this.onDisposed(value);
         }
      }
   }

   @Override
   public final boolean isDisposed() {
      return this.get() == null;
   }
}
