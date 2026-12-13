package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.observers.QueueDrainObserver;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.observers.DisposableObserver;
import io.reactivex.rxjava3.observers.SerializedObserver;
import java.util.Collection;
import java.util.Objects;

public final class ObservableBufferExactBoundary<T, U extends Collection<? super T>, B> extends AbstractObservableWithUpstream<T, U> {
   final ObservableSource<B> boundary;
   final Supplier<U> bufferSupplier;

   public ObservableBufferExactBoundary(ObservableSource<T> source, ObservableSource<B> boundary, Supplier<U> bufferSupplier) {
      super(source);
      this.boundary = boundary;
      this.bufferSupplier = bufferSupplier;
   }

   @Override
   protected void subscribeActual(Observer<? super U> t) {
      this.source.subscribe(new ObservableBufferExactBoundary.BufferExactBoundaryObserver<>(new SerializedObserver<>(t), this.bufferSupplier, this.boundary));
   }

   static final class BufferBoundaryObserver<T, U extends Collection<? super T>, B> extends DisposableObserver<B> {
      final ObservableBufferExactBoundary.BufferExactBoundaryObserver<T, U, B> parent;

      BufferBoundaryObserver(ObservableBufferExactBoundary.BufferExactBoundaryObserver<T, U, B> parent) {
         this.parent = parent;
      }

      @Override
      public void onNext(B t) {
         this.parent.next();
      }

      @Override
      public void onError(Throwable t) {
         this.parent.onError(t);
      }

      @Override
      public void onComplete() {
         this.parent.onComplete();
      }
   }

   static final class BufferExactBoundaryObserver<T, U extends Collection<? super T>, B> extends QueueDrainObserver<T, U, U> implements Disposable {
      final Supplier<U> bufferSupplier;
      final ObservableSource<B> boundary;
      Disposable upstream;
      Disposable other;
      U buffer;

      BufferExactBoundaryObserver(Observer<? super U> actual, Supplier<U> bufferSupplier, ObservableSource<B> boundary) {
         super(actual, new MpscLinkedQueue());
         this.bufferSupplier = bufferSupplier;
         this.boundary = boundary;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;

            U b;
            try {
               b = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.cancelled = true;
               d.dispose();
               EmptyDisposable.error(e, this.downstream);
               return;
            }

            this.buffer = b;
            ObservableBufferExactBoundary.BufferBoundaryObserver<T, U, B> bs = new ObservableBufferExactBoundary.BufferBoundaryObserver<>(this);
            this.other = bs;
            this.downstream.onSubscribe(this);
            if (!this.cancelled) {
               this.boundary.subscribe(bs);
            }
         }
      }

      @Override
      public void onNext(T t) {
         synchronized (this) {
            U b = this.buffer;
            if (b != null) {
               b.add(t);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         this.dispose();
         this.downstream.onError(t);
      }

      @Override
      public void onComplete() {
         U b;
         synchronized (this) {
            b = this.buffer;
            if (b == null) {
               return;
            }

            this.buffer = null;
         }

         this.queue.offer(b);
         this.done = true;
         if (this.enter()) {
            QueueDrainHelper.drainLoop(this.queue, this.downstream, false, this, this);
         }
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.other.dispose();
            this.upstream.dispose();
            if (this.enter()) {
               this.queue.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void next() {
         U next;
         try {
            next = Objects.requireNonNull(this.bufferSupplier.get(), "The buffer supplied is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.dispose();
            this.downstream.onError(e);
            return;
         }

         U b;
         synchronized (this) {
            b = this.buffer;
            if (b == null) {
               return;
            }

            this.buffer = next;
         }

         this.fastPathEmit(b, false, this);
      }

      public void accept(Observer<? super U> a, U v) {
         this.downstream.onNext(v);
      }
   }
}
