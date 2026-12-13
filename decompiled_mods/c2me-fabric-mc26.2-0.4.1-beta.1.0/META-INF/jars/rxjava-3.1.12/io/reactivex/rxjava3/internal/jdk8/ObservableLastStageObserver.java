package io.reactivex.rxjava3.internal.jdk8;

import java.util.NoSuchElementException;

public final class ObservableLastStageObserver<T> extends ObservableStageObserver<T> {
   final boolean hasDefault;
   final T defaultItem;

   public ObservableLastStageObserver(boolean hasDefault, T defaultItem) {
      this.hasDefault = hasDefault;
      this.defaultItem = defaultItem;
   }

   @Override
   public void onNext(T t) {
      this.value = t;
   }

   @Override
   public void onComplete() {
      if (!this.isDone()) {
         T v = this.value;
         this.clear();
         if (v != null) {
            this.complete(v);
         } else if (this.hasDefault) {
            this.complete(this.defaultItem);
         } else {
            this.completeExceptionally(new NoSuchElementException());
         }
      }
   }
}
