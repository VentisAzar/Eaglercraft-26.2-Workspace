package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.internal.util.BlockingHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.observers.DisposableObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public final class BlockingObservableNext<T> implements Iterable<T> {
   final ObservableSource<T> source;

   public BlockingObservableNext(ObservableSource<T> source) {
      this.source = source;
   }

   @Override
   public Iterator<T> iterator() {
      BlockingObservableNext.NextObserver<T> nextObserver = new BlockingObservableNext.NextObserver<>();
      return new BlockingObservableNext.NextIterator<>(this.source, nextObserver);
   }

   static final class NextIterator<T> implements Iterator<T> {
      private final BlockingObservableNext.NextObserver<T> observer;
      private final ObservableSource<T> items;
      private T next;
      private boolean hasNext = true;
      private boolean isNextConsumed = true;
      private Throwable error;
      private boolean started;

      NextIterator(ObservableSource<T> items, BlockingObservableNext.NextObserver<T> observer) {
         this.items = items;
         this.observer = observer;
      }

      @Override
      public boolean hasNext() {
         if (this.error != null) {
            throw ExceptionHelper.wrapOrThrow(this.error);
         } else {
            return !this.hasNext ? false : !this.isNextConsumed || this.moveToNext();
         }
      }

      private boolean moveToNext() {
         if (!this.started) {
            this.started = true;
            this.observer.setWaiting();
            new ObservableMaterialize<>(this.items).subscribe(this.observer);
         }

         Notification<T> nextNotification;
         try {
            nextNotification = this.observer.takeNext();
         } catch (InterruptedException e) {
            this.observer.dispose();
            this.error = e;
            throw ExceptionHelper.wrapOrThrow(e);
         }

         if (nextNotification.isOnNext()) {
            this.isNextConsumed = false;
            this.next = nextNotification.getValue();
            return true;
         }

         this.hasNext = false;
         if (nextNotification.isOnComplete()) {
            return false;
         }

         this.error = nextNotification.getError();
         throw ExceptionHelper.wrapOrThrow(this.error);
      }

      @Override
      public T next() {
         if (this.error != null) {
            throw ExceptionHelper.wrapOrThrow(this.error);
         } else if (this.hasNext()) {
            this.isNextConsumed = true;
            return this.next;
         } else {
            throw new NoSuchElementException("No more elements");
         }
      }

      @Override
      public void remove() {
         throw new UnsupportedOperationException("Read only iterator");
      }
   }

   static final class NextObserver<T> extends DisposableObserver<Notification<T>> {
      private final BlockingQueue<Notification<T>> buf = new ArrayBlockingQueue<>(1);
      final AtomicInteger waiting = new AtomicInteger();

      @Override
      public void onComplete() {
      }

      @Override
      public void onError(Throwable e) {
         RxJavaPlugins.onError(e);
      }

      public void onNext(Notification<T> args) {
         if (this.waiting.getAndSet(0) == 1 || !args.isOnNext()) {
            Notification<T> toOffer = args;

            while (!this.buf.offer(toOffer)) {
               Notification<T> concurrentItem = this.buf.poll();
               if (concurrentItem != null && !concurrentItem.isOnNext()) {
                  toOffer = concurrentItem;
               }
            }
         }
      }

      public Notification<T> takeNext() throws InterruptedException {
         this.setWaiting();
         BlockingHelper.verifyNonBlocking();
         return this.buf.take();
      }

      void setWaiting() {
         this.waiting.set(1);
      }
   }
}
