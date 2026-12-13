package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.operators.SimpleQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableConcatMapMaybe<T, R> extends Observable<R> {
   final Observable<T> source;
   final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
   final ErrorMode errorMode;
   final int prefetch;

   public ObservableConcatMapMaybe(Observable<T> source, Function<? super T, ? extends MaybeSource<? extends R>> mapper, ErrorMode errorMode, int prefetch) {
      this.source = source;
      this.mapper = mapper;
      this.errorMode = errorMode;
      this.prefetch = prefetch;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      if (!ScalarXMapZHelper.tryAsMaybe(this.source, this.mapper, observer)) {
         this.source.subscribe(new ObservableConcatMapMaybe.ConcatMapMaybeMainObserver<>(observer, this.mapper, this.prefetch, this.errorMode));
      }
   }

   static final class ConcatMapMaybeMainObserver<T, R> extends ConcatMapXMainObserver<T> {
      private static final long serialVersionUID = -9140123220065488293L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
      final ObservableConcatMapMaybe.ConcatMapMaybeMainObserver.ConcatMapMaybeObserver<R> inner;
      R item;
      volatile int state;
      static final int STATE_INACTIVE = 0;
      static final int STATE_ACTIVE = 1;
      static final int STATE_RESULT_VALUE = 2;

      ConcatMapMaybeMainObserver(
         Observer<? super R> downstream, Function<? super T, ? extends MaybeSource<? extends R>> mapper, int prefetch, ErrorMode errorMode
      ) {
         super(prefetch, errorMode);
         this.downstream = downstream;
         this.mapper = mapper;
         this.inner = new ObservableConcatMapMaybe.ConcatMapMaybeMainObserver.ConcatMapMaybeObserver<>(this);
      }

      @Override
      void onSubscribeDownstream() {
         this.downstream.onSubscribe(this);
      }

      @Override
      void clearValue() {
         this.item = null;
      }

      void innerSuccess(R item) {
         this.item = item;
         this.state = 2;
         this.drain();
      }

      void innerComplete() {
         this.state = 0;
         this.drain();
      }

      void innerError(Throwable ex) {
         if (this.errors.tryAddThrowableOrReport(ex)) {
            if (this.errorMode != ErrorMode.END) {
               this.upstream.dispose();
            }

            this.state = 0;
            this.drain();
         }
      }

      @Override
      void disposeInner() {
         this.inner.dispose();
      }

      @Override
      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super R> downstream = this.downstream;
            ErrorMode errorMode = this.errorMode;
            SimpleQueue<T> queue = this.queue;
            AtomicThrowable errors = this.errors;

            while (true) {
               if (this.disposed) {
                  queue.clear();
                  this.item = null;
               } else {
                  int s = this.state;
                  if (errors.get() != null && (errorMode == ErrorMode.IMMEDIATE || errorMode == ErrorMode.BOUNDARY && s == 0)) {
                     queue.clear();
                     this.item = null;
                     errors.tryTerminateConsumer(downstream);
                     return;
                  }

                  if (s == 0) {
                     boolean d = this.done;

                     T v;
                     try {
                        v = queue.poll();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.disposed = true;
                        this.upstream.dispose();
                        errors.tryAddThrowableOrReport(ex);
                        errors.tryTerminateConsumer(downstream);
                        return;
                     }

                     boolean empty = v == null;
                     if (d && empty) {
                        errors.tryTerminateConsumer(downstream);
                        return;
                     }

                     if (!empty) {
                        MaybeSource<? extends R> ms;
                        try {
                           ms = Objects.requireNonNull((MaybeSource<? extends R>)this.mapper.apply(v), "The mapper returned a null MaybeSource");
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           this.upstream.dispose();
                           queue.clear();
                           errors.tryAddThrowableOrReport(ex);
                           errors.tryTerminateConsumer(downstream);
                           return;
                        }

                        this.state = 1;
                        ms.subscribe(this.inner);
                     }
                  } else if (s == 2) {
                     R w = this.item;
                     this.item = null;
                     downstream.onNext(w);
                     this.state = 0;
                     continue;
                  }
               }

               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }

      static final class ConcatMapMaybeObserver<R> extends AtomicReference<Disposable> implements MaybeObserver<R> {
         private static final long serialVersionUID = -3051469169682093892L;
         final ObservableConcatMapMaybe.ConcatMapMaybeMainObserver<?, R> parent;

         ConcatMapMaybeObserver(ObservableConcatMapMaybe.ConcatMapMaybeMainObserver<?, R> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.replace(this, d);
         }

         @Override
         public void onSuccess(R t) {
            this.parent.innerSuccess(t);
         }

         @Override
         public void onError(Throwable e) {
            this.parent.innerError(e);
         }

         @Override
         public void onComplete() {
            this.parent.innerComplete();
         }

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
