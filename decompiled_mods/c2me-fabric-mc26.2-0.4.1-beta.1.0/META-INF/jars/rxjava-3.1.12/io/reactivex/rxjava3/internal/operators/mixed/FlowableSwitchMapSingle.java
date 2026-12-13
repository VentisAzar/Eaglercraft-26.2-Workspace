package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSwitchMapSingle<T, R> extends Flowable<R> {
   final Flowable<T> source;
   final Function<? super T, ? extends SingleSource<? extends R>> mapper;
   final boolean delayErrors;

   public FlowableSwitchMapSingle(Flowable<T> source, Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean delayErrors) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new FlowableSwitchMapSingle.SwitchMapSingleSubscriber<>(s, this.mapper, this.delayErrors));
   }

   static final class SwitchMapSingleSubscriber<T, R> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -5402190102429853762L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends SingleSource<? extends R>> mapper;
      final boolean delayErrors;
      final AtomicThrowable errors;
      final AtomicLong requested;
      final AtomicReference<FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R>> inner;
      static final FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<Object> INNER_DISPOSED = new FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<>(
         null
      );
      Subscription upstream;
      volatile boolean done;
      volatile boolean cancelled;
      long emitted;

      SwitchMapSingleSubscriber(Subscriber<? super R> downstream, Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean delayErrors) {
         this.downstream = downstream;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.errors = new AtomicThrowable();
         this.requested = new AtomicLong();
         this.inner = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R> current = this.inner.get();
         if (current != null) {
            current.dispose();
         }

         SingleSource<? extends R> ss;
         try {
            ss = Objects.requireNonNull((SingleSource<? extends R>)this.mapper.apply(t), "The mapper returned a null SingleSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.cancel();
            this.inner.getAndSet((FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R>)INNER_DISPOSED);
            this.onError(ex);
            return;
         }

         FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R> observer = new FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<>(
            this
         );

         while (true) {
            current = this.inner.get();
            if (current == INNER_DISPOSED) {
               break;
            }

            if (this.inner.compareAndSet(current, observer)) {
               ss.subscribe(observer);
               break;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            if (!this.delayErrors) {
               this.disposeInner();
            }

            this.done = true;
            this.drain();
         }
      }

      public void onComplete() {
         this.done = true;
         this.drain();
      }

      void disposeInner() {
         FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R> current = this.inner
            .getAndSet((FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R>)INNER_DISPOSED);
         if (current != null && current != INNER_DISPOSED) {
            current.dispose();
         }
      }

      public void request(long n) {
         BackpressureHelper.add(this.requested, n);
         this.drain();
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         this.disposeInner();
         this.errors.tryTerminateAndReport();
      }

      void innerError(FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R> sender, Throwable ex) {
         if (this.inner.compareAndSet(sender, null)) {
            if (this.errors.tryAddThrowableOrReport(ex)) {
               if (!this.delayErrors) {
                  this.upstream.cancel();
                  this.disposeInner();
               }

               this.drain();
            }
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super R> downstream = this.downstream;
            AtomicThrowable errors = this.errors;
            AtomicReference<FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R>> inner = this.inner;
            AtomicLong requested = this.requested;
            long emitted = this.emitted;

            while (!this.cancelled) {
               if (errors.get() != null && !this.delayErrors) {
                  errors.tryTerminateConsumer(downstream);
                  return;
               }

               boolean d = this.done;
               FlowableSwitchMapSingle.SwitchMapSingleSubscriber.SwitchMapSingleObserver<R> current = inner.get();
               boolean empty = current == null;
               if (d && empty) {
                  errors.tryTerminateConsumer(downstream);
                  return;
               }

               if (!empty && current.item != null && emitted != requested.get()) {
                  inner.compareAndSet(current, null);
                  downstream.onNext(current.item);
                  emitted++;
               } else {
                  this.emitted = emitted;
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               }
            }
         }
      }

      static final class SwitchMapSingleObserver<R> extends AtomicReference<Disposable> implements SingleObserver<R> {
         private static final long serialVersionUID = 8042919737683345351L;
         final FlowableSwitchMapSingle.SwitchMapSingleSubscriber<?, R> parent;
         volatile R item;

         SwitchMapSingleObserver(FlowableSwitchMapSingle.SwitchMapSingleSubscriber<?, R> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onSuccess(R t) {
            this.item = t;
            this.parent.drain();
         }

         @Override
         public void onError(Throwable e) {
            this.parent.innerError(this, e);
         }

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
