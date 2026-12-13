package io.reactivex.rxjava3.internal.jdk8;

import java.util.NoSuchElementException;
import org.reactivestreams.Subscription;

public final class FlowableFirstStageSubscriber<T> extends FlowableStageSubscriber<T> {
   final boolean hasDefault;
   final T defaultItem;

   public FlowableFirstStageSubscriber(boolean hasDefault, T defaultItem) {
      this.hasDefault = hasDefault;
      this.defaultItem = defaultItem;
   }

   public void onNext(T t) {
      this.complete(t);
   }

   public void onComplete() {
      if (!this.isDone()) {
         this.clear();
         if (this.hasDefault) {
            this.complete(this.defaultItem);
         } else {
            this.completeExceptionally(new NoSuchElementException());
         }
      }
   }

   @Override
   protected void afterSubscribe(Subscription s) {
      s.request(1L);
   }
}
