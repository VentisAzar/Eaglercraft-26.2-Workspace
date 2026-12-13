package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.observers.DefaultObserver;
import java.util.Iterator;
import java.util.NoSuchElementException;

public final class BlockingObservableMostRecent<T> implements Iterable<T> {
   final ObservableSource<T> source;
   final T initialValue;

   public BlockingObservableMostRecent(ObservableSource<T> source, T initialValue) {
      this.source = source;
      this.initialValue = initialValue;
   }

   @Override
   public Iterator<T> iterator() {
      BlockingObservableMostRecent.MostRecentObserver<T> mostRecentObserver = new BlockingObservableMostRecent.MostRecentObserver<>(this.initialValue);
      this.source.subscribe(mostRecentObserver);
      return mostRecentObserver.getIterable();
   }

   static final class MostRecentObserver<T> extends DefaultObserver<T> {
      volatile Object value;

      MostRecentObserver(T value) {
         this.value = NotificationLite.next(value);
      }

      @Override
      public void onComplete() {
         this.value = NotificationLite.complete();
      }

      @Override
      public void onError(Throwable e) {
         this.value = NotificationLite.error(e);
      }

      @Override
      public void onNext(T args) {
         this.value = NotificationLite.next(args);
      }

      public BlockingObservableMostRecent.MostRecentObserver<T>.MostRecentIterator getIterable() {
         return new BlockingObservableMostRecent.MostRecentObserver.MostRecentIterator();
      }

      final class MostRecentIterator implements Iterator<T> {
         private Object buf;

         @Override
         public boolean hasNext() {
            this.buf = MostRecentObserver.this.value;
            return !NotificationLite.isComplete(this.buf);
         }

         @Override
         public T next() {
            try {
               if (this.buf == null) {
                  this.buf = MostRecentObserver.this.value;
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
