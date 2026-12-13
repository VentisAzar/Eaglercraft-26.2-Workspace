package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableCombineLatest<T, R> extends Observable<R> {
   final ObservableSource<? extends T>[] sources;
   final Iterable<? extends ObservableSource<? extends T>> sourcesIterable;
   final Function<? super Object[], ? extends R> combiner;
   final int bufferSize;
   final boolean delayError;

   public ObservableCombineLatest(
      ObservableSource<? extends T>[] sources,
      Iterable<? extends ObservableSource<? extends T>> sourcesIterable,
      Function<? super Object[], ? extends R> combiner,
      int bufferSize,
      boolean delayError
   ) {
      this.sources = sources;
      this.sourcesIterable = sourcesIterable;
      this.combiner = combiner;
      this.bufferSize = bufferSize;
      this.delayError = delayError;
   }

   @Override
   public void subscribeActual(Observer<? super R> observer) {
      ObservableSource<? extends T>[] sources = this.sources;
      int count = 0;
      if (sources == null) {
         sources = new ObservableSource[8];

         try {
            for (ObservableSource<? extends T> p : this.sourcesIterable) {
               if (count == sources.length) {
                  ObservableSource<? extends T>[] b = new ObservableSource[count + (count >> 2)];
                  System.arraycopy(sources, 0, b, 0, count);
                  sources = b;
               }

               sources[count++] = Objects.requireNonNull(p, "The Iterator returned a null ObservableSource");
            }
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptyDisposable.error(ex, observer);
            return;
         }
      } else {
         count = sources.length;
      }

      if (count == 0) {
         EmptyDisposable.complete(observer);
      } else {
         ObservableCombineLatest.LatestCoordinator<T, R> lc = new ObservableCombineLatest.LatestCoordinator<>(
            observer, this.combiner, count, this.bufferSize, this.delayError
         );
         lc.subscribe(sources);
      }
   }

   static final class CombinerObserver<T, R> extends AtomicReference<Disposable> implements Observer<T> {
      private static final long serialVersionUID = -4823716997131257941L;
      final ObservableCombineLatest.LatestCoordinator<T, R> parent;
      final int index;

      CombinerObserver(ObservableCombineLatest.LatestCoordinator<T, R> parent, int index) {
         this.parent = parent;
         this.index = index;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onNext(T t) {
         this.parent.innerNext(this.index, t);
      }

      @Override
      public void onError(Throwable t) {
         this.parent.innerError(this.index, t);
      }

      @Override
      public void onComplete() {
         this.parent.innerComplete(this.index);
      }

      public void dispose() {
         DisposableHelper.dispose(this);
      }
   }

   static final class LatestCoordinator<T, R> extends AtomicInteger implements Disposable {
      private static final long serialVersionUID = 8567835998786448817L;
      final Observer<? super R> downstream;
      final Function<? super Object[], ? extends R> combiner;
      final ObservableCombineLatest.CombinerObserver<T, R>[] observers;
      Object[] latest;
      final SpscLinkedArrayQueue<Object[]> queue;
      final boolean delayError;
      volatile boolean cancelled;
      volatile boolean done;
      final AtomicThrowable errors = new AtomicThrowable();
      int active;
      int complete;

      LatestCoordinator(Observer<? super R> actual, Function<? super Object[], ? extends R> combiner, int count, int bufferSize, boolean delayError) {
         this.downstream = actual;
         this.combiner = combiner;
         this.delayError = delayError;
         this.latest = new Object[count];
         ObservableCombineLatest.CombinerObserver<T, R>[] as = new ObservableCombineLatest.CombinerObserver[count];

         for (int i = 0; i < count; i++) {
            as[i] = new ObservableCombineLatest.CombinerObserver<>(this, i);
         }

         this.observers = as;
         this.queue = new SpscLinkedArrayQueue<>(bufferSize);
      }

      public void subscribe(ObservableSource<? extends T>[] sources) {
         Observer<T>[] as = this.observers;
         int len = as.length;
         this.downstream.onSubscribe(this);

         for (int i = 0; i < len; i++) {
            if (this.done || this.cancelled) {
               return;
            }

            sources[i].subscribe(as[i]);
         }
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.cancelSources();
            this.drain();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void cancelSources() {
         for (ObservableCombineLatest.CombinerObserver<T, R> observer : this.observers) {
            observer.dispose();
         }
      }

      void clear(SpscLinkedArrayQueue<?> q) {
         synchronized (this) {
            this.latest = null;
         }

         q.clear();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            SpscLinkedArrayQueue<Object[]> q = this.queue;
            Observer<? super R> a = this.downstream;
            boolean delayError = this.delayError;
            int missed = 1;

            while (!this.cancelled) {
               if (!delayError && this.errors.get() != null) {
                  this.cancelSources();
                  this.clear(q);
                  this.errors.tryTerminateConsumer(a);
                  return;
               }

               boolean d = this.done;
               Object[] s = q.poll();
               boolean empty = s == null;
               if (d && empty) {
                  this.clear(q);
                  this.errors.tryTerminateConsumer(a);
                  return;
               }

               if (empty) {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               } else {
                  R v;
                  try {
                     v = Objects.requireNonNull((R)this.combiner.apply(s), "The combiner returned a null value");
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.errors.tryAddThrowableOrReport(ex);
                     this.cancelSources();
                     this.clear(q);
                     this.errors.tryTerminateConsumer(a);
                     return;
                  }

                  a.onNext(v);
               }
            }

            this.clear(q);
            this.errors.tryTerminateAndReport();
         }
      }

      void innerNext(int index, T item) {
         boolean shouldDrain = false;
         synchronized (this) {
            Object[] latest = this.latest;
            if (latest == null) {
               return;
            }

            Object o = latest[index];
            int a = this.active;
            if (o == null) {
               this.active = ++a;
            }

            latest[index] = item;
            if (a == latest.length) {
               this.queue.offer((Object[])latest.clone());
               shouldDrain = true;
            }
         }

         if (shouldDrain) {
            this.drain();
         }
      }

      void innerError(int index, Throwable ex) {
         if (this.errors.tryAddThrowableOrReport(ex)) {
            boolean cancelOthers = true;
            if (this.delayError) {
               synchronized (this) {
                  Object[] latest = this.latest;
                  if (latest == null) {
                     return;
                  }

                  cancelOthers = latest[index] == null;
                  if (cancelOthers || ++this.complete == latest.length) {
                     this.done = true;
                  }
               }
            }

            if (cancelOthers) {
               this.cancelSources();
            }

            this.drain();
         }
      }

      void innerComplete(int index) {
         boolean cancelOthers = false;
         synchronized (this) {
            Object[] latest = this.latest;
            if (latest == null) {
               return;
            }

            cancelOthers = latest[index] == null;
            if (cancelOthers || ++this.complete == latest.length) {
               this.done = true;
            }
         }

         if (cancelOthers) {
            this.cancelSources();
         }

         this.drain();
      }
   }
}
