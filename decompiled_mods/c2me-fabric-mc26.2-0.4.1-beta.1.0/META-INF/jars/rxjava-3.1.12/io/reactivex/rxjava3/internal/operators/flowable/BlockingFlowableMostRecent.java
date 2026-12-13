package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.subscribers.DefaultSubscriber;
import java.util.NoSuchElementException;

public final class BlockingFlowableMostRecent<T> implements Iterable<T> {
   final Flowable<T> source;
   final T initialValue;

   public BlockingFlowableMostRecent(Flowable<T> source, T initialValue) {
      this.source = source;
      this.initialValue = initialValue;
   }

   @Override
   public java.util.Iterator<T> iterator() {
      BlockingFlowableMostRecent.MostRecentSubscriber<T> mostRecentSubscriber = new BlockingFlowableMostRecent.MostRecentSubscriber<>(this.initialValue);
      this.source.subscribe(mostRecentSubscriber);
      return mostRecentSubscriber.getIterable();
   }

   static final class MostRecentSubscriber<T> extends DefaultSubscriber<T> {
      volatile Object value;

      MostRecentSubscriber(T value) {
         this.value = NotificationLite.next(value);
      }

      public void onComplete() {
         this.value = NotificationLite.complete();
      }

      public void onError(Throwable e) {
         this.value = NotificationLite.error(e);
      }

      public void onNext(T args) {
         this.value = NotificationLite.next(args);
      }

      public BlockingFlowableMostRecent.MostRecentSubscriber<T>.Iterator getIterable() {
         return new BlockingFlowableMostRecent.MostRecentSubscriber.Iterator();
      }

      final class Iterator implements java.util.Iterator<T> {
         private Object buf;

         @Override
         public boolean hasNext() {
            this.buf = MostRecentSubscriber.this.value;
            return !NotificationLite.isComplete(this.buf);
         }

         @Override
         public T next() {
            try {
               if (this.buf == null) {
                  this.buf = MostRecentSubscriber.this.value;
               }

               if (NotificationLite.isComplete(this.buf)) {
                  throw new NoSuchElementException();
               } else if (NotificationLite.isError(this.buf)) {
                  throw ExceptionHelper.wrapOrThrow(NotificationLite.getError(this.buf));
               } else {
                  return NotificationLite.getValue(this.buf);
               }
            } finally {
               this.buf = null;
            }
         }

         @Override
         public void remove() {
            throw new UnsupportedOperationException("Read only iterator");
         }
      }
   }
}
