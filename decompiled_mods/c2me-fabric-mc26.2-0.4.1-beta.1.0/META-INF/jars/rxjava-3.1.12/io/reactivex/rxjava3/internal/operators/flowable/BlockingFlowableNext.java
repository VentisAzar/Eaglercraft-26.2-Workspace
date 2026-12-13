package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.internal.util.BlockingHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.subscribers.DisposableSubscriber;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;

public final class BlockingFlowableNext<T> implements Iterable<T> {
   final Publisher<? extends T> source;

   public BlockingFlowableNext(Publisher<? extends T> source) {
      this.source = source;
   }

   @Override
   public Iterator<T> iterator() {
      BlockingFlowableNext.NextSubscriber<T> nextSubscriber = new BlockingFlowableNext.NextSubscriber<>();
      return new BlockingFlowableNext.NextIterator<>(this.source, nextSubscriber);
   }

   static final class NextIterator<T> implements Iterator<T> {
      private final BlockingFlowableNext.NextSubscriber<T> subscriber;
      private final Publisher<? extends T> items;
      private T next;
      private boolean hasNext = true;
      private boolean isNextConsumed = true;
      private Throwable error;
      private boolean started;

      NextIterator(Publisher<? extends T> items, BlockingFlowableNext.NextSubscriber<T> subscriber) {
         this.items = items;
         this.subscriber = subscriber;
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
         try {
            if (!this.started) {
               this.started = true;
               this.subscriber.setWaiting();
               Flowable.<T>fromPublisher(this.items).materialize().subscribe(this.subscriber);
            }

            Notification<T> nextNotification = this.subscriber.takeNext();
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
         } catch (InterruptedException e) {
            this.subscriber.dispose();
            this.error = e;
            throw ExceptionHelper.wrapOrThrow(e);
         }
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

   static final class NextSubscriber<T> extends DisposableSubscriber<Notification<T>> {
      private final BlockingQueue<Notification<T>> buf = new ArrayBlockingQueue<>(1);
      final AtomicInteger waiting = new AtomicInteger();

      public void onComplete() {
      }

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
