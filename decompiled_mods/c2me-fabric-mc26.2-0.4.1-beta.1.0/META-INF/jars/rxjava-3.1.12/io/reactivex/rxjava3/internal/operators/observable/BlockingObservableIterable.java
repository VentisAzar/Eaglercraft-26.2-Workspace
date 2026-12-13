package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.BlockingHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public final class BlockingObservableIterable<T> implements Iterable<T> {
   final ObservableSource<? extends T> source;
   final int bufferSize;

   public BlockingObservableIterable(ObservableSource<? extends T> source, int bufferSize) {
      this.source = source;
      this.bufferSize = bufferSize;
   }

   @Override
   public Iterator<T> iterator() {
      BlockingObservableIterable.BlockingObservableIterator<T> it = new BlockingObservableIterable.BlockingObservableIterator<>(this.bufferSize);
      this.source.subscribe(it);
      return it;
   }

   static final class BlockingObservableIterator<T> extends AtomicReference<Disposable> implements Observer<T>, Iterator<T>, Disposable {
      private static final long serialVersionUID = 6695226475494099826L;
      final SpscLinkedArrayQueue<T> queue;
      final Lock lock;
      final Condition condition;
      volatile boolean done;
      volatile Throwable error;

      BlockingObservableIterator(int batchSize) {
         this.queue = new SpscLinkedArrayQueue<>(batchSize);
         this.lock = new ReentrantLock();
         this.condition = this.lock.newCondition();
      }

      @Override
      public boolean hasNext() {
         while (!this.isDisposed()) {
            boolean d = this.done;
            boolean empty = this.queue.isEmpty();
            if (d) {
               Throwable e = this.error;
               if (e != null) {
                  throw ExceptionHelper.wrapOrThrow(e);
               }

               if (empty) {
                  return false;
               }
            }

            if (!empty) {
               return true;
            }

            try {
               BlockingHelper.verifyNonBlocking();
               this.lock.lock();

               try {
                  while (!this.done && this.queue.isEmpty() && !this.isDisposed()) {
                     this.condition.await();
                  }
               } finally {
                  this.lock.unlock();
               }
            } catch (InterruptedException ex) {
               DisposableHelper.dispose(this);
               this.signalConsumer();
               throw ExceptionHelper.wrapOrThrow(ex);
            }
         }

         Throwable e = this.error;
         if (e != null) {
            throw ExceptionHelper.wrapOrThrow(e);
         } else {
            return false;
         }
      }

      @Override
      public T next() {
         if (this.hasNext()) {
            return this.queue.poll();
         } else {
            throw new NoSuchElementException();
         }
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onNext(T t) {
         this.queue.offer(t);
         this.signalConsumer();
      }

      @Override
      public void onError(Throwable t) {
         this.error = t;
         this.done = true;
         this.signalConsumer();
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.signalConsumer();
      }

      void signalConsumer() {
         this.lock.lock();

         try {
            this.condition.signalAll();
         } finally {
            this.lock.unlock();
         }
      }

      @Override
      public void remove() {
         throw new UnsupportedOperationException("remove");
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         this.signalConsumer();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }
   }
}
