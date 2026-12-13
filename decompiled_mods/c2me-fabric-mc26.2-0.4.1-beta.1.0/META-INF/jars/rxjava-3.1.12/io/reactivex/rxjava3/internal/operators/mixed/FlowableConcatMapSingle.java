package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.operators.SimpleQueue;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableConcatMapSingle<T, R> extends Flowable<R> {
   final Flowable<T> source;
   final Function<? super T, ? extends SingleSource<? extends R>> mapper;
   final ErrorMode errorMode;
   final int prefetch;

   public FlowableConcatMapSingle(Flowable<T> source, Function<? super T, ? extends SingleSource<? extends R>> mapper, ErrorMode errorMode, int prefetch) {
      this.source = source;
      this.mapper = mapper;
      this.errorMode = errorMode;
      this.prefetch = prefetch;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new FlowableConcatMapSingle.ConcatMapSingleSubscriber<>(s, this.mapper, this.prefetch, this.errorMode));
   }

   static final class ConcatMapSingleSubscriber<T, R> extends ConcatMapXMainSubscriber<T> implements Subscription {
      private static final long serialVersionUID = -9140123220065488293L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends SingleSource<? extends R>> mapper;
      final AtomicLong requested;
      final FlowableConcatMapSingle.ConcatMapSingleSubscriber.ConcatMapSingleObserver<R> inner;
      long emitted;
      int consumed;
      R item;
      volatile int state;
      static final int STATE_INACTIVE = 0;
      static final int STATE_ACTIVE = 1;
      static final int STATE_RESULT_VALUE = 2;

      ConcatMapSingleSubscriber(
         Subscriber<? super R> downstream, Function<? super T, ? extends SingleSource<? extends R>> mapper, int prefetch, ErrorMode errorMode
      ) {
         super(prefetch, errorMode);
         this.downstream = downstream;
         this.mapper = mapper;
         this.requested = new AtomicLong();
         this.inner = new FlowableConcatMapSingle.ConcatMapSingleSubscriber.ConcatMapSingleObserver<>(this);
      }

      @Override
      void onSubscribeDownstream() {
         this.downstream.onSubscribe(this);
      }

      public void request(long n) {
         BackpressureHelper.add(this.requested, n);
         this.drain();
      }

      public void cancel() {
         this.stop();
      }

      @Override
      void clearValue() {
         this.item = null;
      }

      @Override
      void disposeInner() {
         this.inner.dispose();
      }

      void innerSuccess(R item) {
         this.item = item;
         this.state = 2;
         this.drain();
      }

      void innerError(Throwable ex) {
         if (this.errors.tryAddThrowableOrReport(ex)) {
            if (this.errorMode != ErrorMode.END) {
               this.upstream.cancel();
            }

            this.state = 0;
            this.drain();
         }
      }

      @Override
      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super R> downstream = this.downstream;
            ErrorMode errorMode = this.errorMode;
            SimpleQueue<T> queue = this.queue;
            AtomicThrowable errors = this.errors;
            AtomicLong requested = this.requested;
            int limit = this.prefetch - (this.prefetch >> 1);
            boolean syncFused = this.syncFused;

            while (true) {
               if (this.cancelled) {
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
                        this.upstream.cancel();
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
                        if (!syncFused) {
                           int c = this.consumed + 1;
                           if (c == limit) {
                              this.consumed = 0;
                              this.upstream.request(limit);
                           } else {
                              this.consumed = c;
                           }
                        }

                        SingleSource<? extends R> ss;
                        try {
                           ss = Objects.requireNonNull((SingleSource<? extends R>)this.mapper.apply(v), "The mapper returned a null SingleSource");
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           this.upstream.cancel();
                           queue.clear();
                           errors.tryAddThrowableOrReport(ex);
                           errors.tryTerminateConsumer(downstream);
                           return;
                        }

                        this.state = 1;
                        ss.subscribe(this.inner);
                     }
                  } else if (s == 2) {
                     long e = this.emitted;
                     if (e != requested.get()) {
                        R w = this.item;
                        this.item = null;
                        downstream.onNext(w);
                        this.emitted = e + 1L;
                        this.state = 0;
                        continue;
                     }
                  }
               }

               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }

      static final class ConcatMapSingleObserver<R> extends AtomicReference<Disposable> implements SingleObserver<R> {
         private static final long serialVersionUID = -3051469169682093892L;
         final FlowableConcatMapSingle.ConcatMapSingleSubscriber<?, R> parent;

         ConcatMapSingleObserver(FlowableConcatMapSingle.ConcatMapSingleSubscriber<?, R> parent) {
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

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
