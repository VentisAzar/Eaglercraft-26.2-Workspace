package io.reactivex.rxjava3.internal.jdk8;

import java.util.NoSuchElementException;

public final class ObservableSingleStageObserver<T> extends ObservableStageObserver<T> {
   final boolean hasDefault;
   final T defaultItem;

   public ObservableSingleStageObserver(boolean hasDefault, T defaultItem) {
      this.hasDefault = hasDefault;
      this.defaultItem = defaultItem;
   }

   @Override
   public void onNext(T t) {
      if (this.value != null) {
         this.value = null;
         this.completeExceptionally(new IllegalArgumentException("Sequence contains more than one element!"));
      } else {
         this.value = t;
      }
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
