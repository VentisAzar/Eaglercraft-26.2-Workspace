package io.reactivex.rxjava3.disposables;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;

final class AutoCloseableDisposable extends ReferenceDisposable<AutoCloseable> {
   private static final long serialVersionUID = -6646144244598696847L;

   AutoCloseableDisposable(AutoCloseable value) {
      super(value);
   }

   protected void onDisposed(@NonNull AutoCloseable value) {
      try {
         value.close();
      } catch (Throwable ex) {
         throw ExceptionHelper.wrapOrThrow(ex);
      }
   }

   @Override
   public String toString() {
      return "AutoCloseableDisposable(disposed=" + this.isDisposed() + ", " + this.get() + ")";
   }
}
