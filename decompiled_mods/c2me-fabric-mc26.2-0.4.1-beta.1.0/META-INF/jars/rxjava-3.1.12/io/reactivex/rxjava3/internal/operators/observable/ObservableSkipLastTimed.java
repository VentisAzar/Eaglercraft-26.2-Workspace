package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class ObservableSkipLastTimed<T> extends AbstractObservableWithUpstream<T, T> {
   final long time;
   final TimeUnit unit;
   final Scheduler scheduler;
   final int bufferSize;
   final boolean delayError;

   public ObservableSkipLastTimed(ObservableSource<T> source, long time, TimeUnit unit, Scheduler scheduler, int bufferSize, boolean delayError) {
      super(source);
      this.time = time;
      this.unit = unit;
      this.scheduler = scheduler;
      this.bufferSize = bufferSize;
      this.delayError = delayError;
   }

   @Override
   public void subscribeActual(Observer<? super T> t) {
      this.source.subscribe(new ObservableSkipLastTimed.SkipLastTimedObserver<>(t, this.time, this.unit, this.scheduler, this.bufferSize, this.delayError));
   }

   static final class SkipLastTimedObserver<T> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -5677354903406201275L;
      final Observer<? super T> downstream;
      final long time;
      final TimeUnit unit;
      final Scheduler scheduler;
      final SpscLinkedArrayQueue<Object> queue;
      final boolean delayError;
      Disposable upstream;
      volatile boolean cancelled;
      volatile boolean done;
      Throwable error;

      SkipLastTimedObserver(Observer<? super T> actual, long time, TimeUnit unit, Scheduler scheduler, int bufferSize, boolean delayError) {
         this.downstream = actual;
         this.time = time;
         this.unit = unit;
         this.scheduler = scheduler;
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
         this.delayError = delayError;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         SpscLinkedArrayQueue<Object> q = this.queue;
         long now = this.scheduler.now(this.unit);
         q.offer(now, t);
         this.drain();
      }

      @Override
      public void onError(Throwable t) {
         this.error = t;
         this.done = true;
         this.drain();
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.drain();
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.dispose();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super T> a = this.downstream;
            SpscLinkedArrayQueue<Object> q = this.queue;
            boolean delayError = this.delayError;
            TimeUnit unit = this.unit;
            Scheduler scheduler = this.scheduler;
            long time = this.time;

            while (!this.cancelled) {
               boolean d = this.done;
               Long ts = (Long)q.peek();
               boolean empty = ts == null;
               long now = scheduler.now(unit);
               if (!empty && ts > now - time) {
                  empty = true;
               }

               if (d) {
                  if (delayError) {
                     if (empty) {
                        Throwable e = this.error;
                        if (e != null) {
                           a.onError(e);
                        } else {
                           a.onComplete();
                        }

                        return;
                     }
                  } else {
                     Throwable e = this.error;
                     if (e != null) {
                        this.queue.clear();
                        a.onError(e);
                        return;
                     }

                     if (empty) {
                        a.onComplete();
                        return;
                     }
                  }
               }

               if (empty) {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               } else {
                  q.poll();
                  T v = (T)q.poll();
                  a.onNext(v);
               }
            }

            this.queue.clear();
         }
      }
   }
}
