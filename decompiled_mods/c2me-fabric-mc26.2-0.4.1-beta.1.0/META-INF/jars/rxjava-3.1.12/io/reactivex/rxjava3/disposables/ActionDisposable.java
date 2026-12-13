package io.reactivex.rxjava3.disposables;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;

final class ActionDisposable extends ReferenceDisposable<Action> {
   private static final long serialVersionUID = -8219729196779211169L;

   ActionDisposable(Action value) {
      super(value);
   }

   protected void onDisposed(@NonNull Action value) {
      try {
         value.run();
      } catch (Throwable ex) {
         throw ExceptionHelper.wrapOrThrow(ex);
      }
   }

   @Override
   public String toString() {
      return "ActionDisposable(disposed=" + this.isDisposed() + ", " + this.get() + ")";
   }
}
