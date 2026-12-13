package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableBufferBoundary<T, U extends Collection<? super T>, Open, Close> extends AbstractObservableWithUpstream<T, U> {
   final Supplier<U> bufferSupplier;
   final ObservableSource<? extends Open> bufferOpen;
   final Function<? super Open, ? extends ObservableSource<? extends Close>> bufferClose;

   public ObservableBufferBoundary(
      ObservableSource<T> source,
      ObservableSource<? extends Open> bufferOpen,
      Function<? super Open, ? extends ObservableSource<? extends Close>> bufferClose,
      Supplier<U> bufferSupplier
   ) {
      super(source);
      this.bufferOpen = bufferOpen;
      this.bufferClose = bufferClose;
      this.bufferSupplier = bufferSupplier;
   }

   @Override
   protected void subscribeActual(Observer<? super U> t) {
      ObservableBufferBoundary.BufferBoundaryObserver<T, U, Open, Close> parent = new ObservableBufferBoundary.BufferBoundaryObserver<>(
         t, this.bufferOpen, this.bufferClose, this.bufferSupplier
      );
      t.onSubscribe(parent);
      this.source.subscribe(parent);
   }

   static final class BufferBoundaryObserver<T, C extends Collection<? super T>, Open, Close> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -8466418554264089604L;
      final Observer<? super C> downstream;
      final Supplier<C> bufferSupplier;
      final ObservableSource<? extends Open> bufferOpen;
      final Function<? super Open, ? extends ObservableSource<? extends Close>> bufferClose;
      final CompositeDisposable observers;
      final AtomicReference<Disposable> upstream;
      final AtomicThrowable errors;
      volatile boolean done;
      final SpscLinkedArrayQueue<C> queue;
      volatile boolean cancelled;
      long index;
      Map<Long, C> buffers;

      BufferBoundaryObserver(
         Observer<? super C> actual,
         ObservableSource<? extends Open> bufferOpen,
         Function<? super Open, ? extends ObservableSource<? extends Close>> bufferClose,
         Supplier<C> bufferSupplier
      ) {
         this.downstream = actual;
         this.bufferSupplier = bufferSupplier;
         this.bufferOpen = bufferOpen;
         this.bufferClose = bufferClose;
         this.queue = new SpscLinkedArrayQueue(Observable.bufferSize());
         this.observers = new CompositeDisposable();
         this.upstream = new AtomicReference<>();
         this.buffers = new LinkedHashMap<>();
         this.errors = new AtomicThrowable();
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this.upstream, d)) {
            ObservableBufferBoundary.BufferBoundaryObserver.BufferOpenObserver<Open> open = new ObservableBufferBoundary.BufferBoundaryObserver.BufferOpenObserver<>(
               this
            );
            this.observers.add(open);
            this.bufferOpen.subscribe(open);
         }
      }

      @Override
      public void onNext(T t) {
         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs != null) {
               for (C b : bufs.values()) {
                  b.add(t);
               }
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            this.observers.dispose();
            synchronized (this) {
               this.buffers = null;
            }

            this.done = true;
            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.observers.dispose();
         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs == null) {
               return;
            }

            for (C b : bufs.values()) {
               this.queue.offer(b);
            }

            this.buffers = null;
         }

         this.done = true;
         this.drain();
      }

      @Override
      public void dispose() {
         if (DisposableHelper.dispose(this.upstream)) {
            this.cancelled = true;
            this.observers.dispose();
            synchronized (this) {
               this.buffers = null;
            }

            if (this.getAndIncrement() != 0) {
               this.queue.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.upstream.get());
      }

      void open(Open token) {
         ObservableSource<? extends Close> p;
         C buf;
         try {
            buf = Objects.requireNonNull(this.bufferSupplier.get(), "The bufferSupplier returned a null Collection");
            p = Objects.requireNonNull((ObservableSource<? extends Close>)this.bufferClose.apply(token), "The bufferClose returned a null ObservableSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            DisposableHelper.dispose(this.upstream);
            this.onError(ex);
            return;
         }

         long idx = (long)(this.index++);
         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs == null) {
               return;
            }

            bufs.put(idx, buf);
         }

         ObservableBufferBoundary.BufferCloseObserver<T, C> bc = new ObservableBufferBoundary.BufferCloseObserver<>(this, idx);
         this.observers.add(bc);
         p.subscribe(bc);
      }

      void openComplete(ObservableBufferBoundary.BufferBoundaryObserver.BufferOpenObserver<Open> os) {
         this.observers.delete(os);
         if (this.observers.size() == 0) {
            DisposableHelper.dispose(this.upstream);
            this.done = true;
            this.drain();
         }
      }

      void close(ObservableBufferBoundary.BufferCloseObserver<T, C> closer, long idx) {
         this.observers.delete(closer);
         boolean makeDone = false;
         if (this.observers.size() == 0) {
            makeDone = true;
            DisposableHelper.dispose(this.upstream);
         }

         synchronized (this) {
            Map<Long, C> bufs = this.buffers;
            if (bufs == null) {
               return;
            }

            this.queue.offer(this.buffers.remove(idx));
         }

         if (makeDone) {
            this.done = true;
         }

         this.drain();
      }

      void boundaryError(Disposable observer, Throwable ex) {
         DisposableHelper.dispose(this.upstream);
         this.observers.delete(observer);
         this.onError(ex);
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super C> a = this.downstream;
            SpscLinkedArrayQueue<C> q = this.queue;

            while (!this.cancelled) {
               boolean d = this.done;
               if (d && this.errors.get() != null) {
                  q.clear();
                  this.errors.tryTerminateConsumer(a);
                  return;
               }

               C v = q.poll();
               boolean empty = v == null;
               if (d && empty) {
                  a.onComplete();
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

            q.clear();
         }
      }

      static final class BufferOpenObserver<Open> extends AtomicReference<Disposable> implements Observer<Open>, Disposable {
         private static final long serialVersionUID = -8498650778633225126L;
         final ObservableBufferBoundary.BufferBoundaryObserver<?, ?, Open, ?> parent;

         BufferOpenObserver(ObservableBufferBoundary.BufferBoundaryObserver<?, ?, Open, ?> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onNext(Open t) {
            this.parent.open(t);
         }

         @Override
         public void onError(Throwable t) {
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.boundaryError(this, t);
         }

         @Override
         public void onComplete() {
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.openComplete(this);
         }

         @Override
         public void dispose() {
            DisposableHelper.dispose(this);
         }

         @Override
         public boolean isDisposed() {
            return this.get() == DisposableHelper.DISPOSED;
         }
      }
   }

   static final class BufferCloseObserver<T, C extends Collection<? super T>> extends AtomicReference<Disposable> implements Observer<Object>, Disposable {
      private static final long serialVersionUID = -8498650778633225126L;
      final ObservableBufferBoundary.BufferBoundaryObserver<T, C, ?, ?> parent;
      final long index;

      BufferCloseObserver(ObservableBufferBoundary.BufferBoundaryObserver<T, C, ?, ?> parent, long index) {
         this.parent = parent;
         this.index = index;
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onNext(Object t) {
         Disposable upstream = this.get();
         if (upstream != DisposableHelper.DISPOSED) {
            this.lazySet(DisposableHelper.DISPOSED);
            upstream.dispose();
            this.parent.close(this, this.index);
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.get() != DisposableHelper.DISPOSED) {
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.boundaryError(this, t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (this.get() != DisposableHelper.DISPOSED) {
            this.lazySet(DisposableHelper.DISPOSED);
            this.parent.close(this, this.index);
         }
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == DisposableHelper.DISPOSED;
      }
   }
}
