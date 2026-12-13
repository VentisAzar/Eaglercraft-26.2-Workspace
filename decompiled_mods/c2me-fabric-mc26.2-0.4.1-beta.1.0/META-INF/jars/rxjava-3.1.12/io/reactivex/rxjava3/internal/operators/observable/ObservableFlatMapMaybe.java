package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableFlatMapMaybe<T, R> extends AbstractObservableWithUpstream<T, R> {
   final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
   final boolean delayErrors;

   public ObservableFlatMapMaybe(ObservableSource<T> source, Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayError) {
      super(source);
      this.mapper = mapper;
      this.delayErrors = delayError;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      this.source.subscribe(new ObservableFlatMapMaybe.FlatMapMaybeObserver<>(observer, this.mapper, this.delayErrors));
   }

   static final class FlatMapMaybeObserver<T, R> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = 8600231336733376951L;
      final Observer<? super R> downstream;
      final boolean delayErrors;
      final CompositeDisposable set;
      final AtomicInteger active;
      final AtomicThrowable errors;
      final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
      final AtomicReference<SpscLinkedArrayQueue<R>> queue;
      Disposable upstream;
      volatile boolean cancelled;

      FlatMapMaybeObserver(Observer<? super R> actual, Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayErrors) {
         this.downstream = actual;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.set = new CompositeDisposable();
         this.errors = new AtomicThrowable();
         this.active = new AtomicInteger(1);
         this.queue = new AtomicReference<>();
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
         MaybeSource<? extends R> ms;
         try {
            ms = Objects.requireNonNull((MaybeSource<? extends R>)this.mapper.apply(t), "The mapper returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.dispose();
            this.onError(ex);
            return;
         }

         this.active.getAndIncrement();
         ObservableFlatMapMaybe.FlatMapMaybeObserver<T, R>.InnerObserver inner = new ObservableFlatMapMaybe.FlatMapMaybeObserver.InnerObserver();
         if (!this.cancelled && this.set.add(inner)) {
            ms.subscribe(inner);
         }
      }

      @Override
      public void onError(Throwable t) {
         this.active.decrementAndGet();
         if (this.errors.tryAddThrowableOrReport(t)) {
            if (!this.delayErrors) {
               this.set.dispose();
            }

            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.active.decrementAndGet();
         this.drain();
      }

      @Override
      public void dispose() {
         this.cancelled = true;
         this.upstream.dispose();
         this.set.dispose();
         this.errors.tryTerminateAndReport();
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void innerSuccess(ObservableFlatMapMaybe.FlatMapMaybeObserver<T, R>.InnerObserver inner, R value) {
         this.set.delete(inner);
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            this.downstream.onNext(value);
            boolean d = this.active.decrementAndGet() == 0;
            SpscLinkedArrayQueue<R> q = this.queue.get();
            if (d && (q == null || q.isEmpty())) {
               this.errors.tryTerminateConsumer(this.downstream);
               return;
            }

            if (this.decrementAndGet() == 0) {
               return;
            }
         } else {
            SpscLinkedArrayQueue<R> q = this.getOrCreateQueue();
            synchronized (q) {
               q.offer(value);
            }

            this.active.decrementAndGet();
            if (this.getAndIncrement() != 0) {
               return;
            }
         }

         this.drainLoop();
      }

      SpscLinkedArrayQueue<R> getOrCreateQueue() {
         SpscLinkedArrayQueue<R> current = this.queue.get();
         if (current != null) {
            return current;
         }

         current = new SpscLinkedArrayQueue(Observable.bufferSize());
         return this.queue.compareAndSet(null, current) ? current : this.queue.get();
      }

      void innerError(ObservableFlatMapMaybe.FlatMapMaybeObserver<T, R>.InnerObserver inner, Throwable e) {
         this.set.delete(inner);
         if (this.errors.tryAddThrowableOrReport(e)) {
            if (!this.delayErrors) {
               this.upstream.dispose();
               this.set.dispose();
            }

            this.active.decrementAndGet();
            this.drain();
         }
      }

      void innerComplete(ObservableFlatMapMaybe.FlatMapMaybeObserver<T, R>.InnerObserver inner) {
         this.set.delete(inner);
         if (this.get() == 0 && this.compareAndSet(0, 1)) {
            boolean d = this.active.decrementAndGet() == 0;
            SpscLinkedArrayQueue<R> q = this.queue.get();
            if (d && (q == null || q.isEmpty())) {
               this.errors.tryTerminateConsumer(this.downstream);
               return;
            }

            if (this.decrementAndGet() == 0) {
               return;
            }

            this.drainLoop();
         } else {
            this.active.decrementAndGet();
            this.drain();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            this.drainLoop();
         }
      }

      void clear() {
         SpscLinkedArrayQueue<R> q = this.queue.get();
         if (q != null) {
            q.clear();
         }
      }

      void drainLoop() {
         int missed = 1;
         Observer<? super R> a = this.downstream;
         AtomicInteger n = this.active;
         AtomicReference<SpscLinkedArrayQueue<R>> qr = this.queue;

         while (!this.cancelled) {
            if (!this.delayErrors) {
               Throwable ex = this.errors.get();
               if (ex != null) {
                  this.clear();
                  this.errors.tryTerminateConsumer(a);
                  return;
               }
            }

            boolean d = n.get() == 0;
            SpscLinkedArrayQueue<R> q = qr.get();
            R v = q != null ? q.poll() : null;
            boolean empty = v == null;
            if (d && empty) {
               this.errors.tryTerminateConsumer(a);
               return;
            }

            if (empty) {
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            } else {
               a.onNext(v);
            }
         }

         this.clear();
      }

      final class InnerObserver extends AtomicReference<Disposable> implements MaybeObserver<R>, Disposable {
         private static final long serialVersionUID = -502562646270949838L;

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onSuccess(R value) {
            FlatMapMaybeObserver.this.innerSuccess(this, value);
         }

         @Override
         public void onError(Throwable e) {
            FlatMapMaybeObserver.this.innerError(this, e);
         }

         @Override
         public void onComplete() {
            FlatMapMaybeObserver.this.innerComplete(this);
         }

         @Override
         public boolean isDisposed() {
            return DisposableHelper.isDisposed(this.get());
         }

         @Override
         public void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
