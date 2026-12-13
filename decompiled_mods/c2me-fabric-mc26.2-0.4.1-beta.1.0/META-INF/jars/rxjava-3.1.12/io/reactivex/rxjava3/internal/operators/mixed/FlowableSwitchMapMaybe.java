package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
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

public final class FlowableSwitchMapMaybe<T, R> extends Flowable<R> {
   final Flowable<T> source;
   final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
   final boolean delayErrors;

   public FlowableSwitchMapMaybe(Flowable<T> source, Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayErrors) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber<>(s, this.mapper, this.delayErrors));
   }

   static final class SwitchMapMaybeSubscriber<T, R> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -5402190102429853762L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends MaybeSource<? extends R>> mapper;
      final boolean delayErrors;
      final AtomicThrowable errors;
      final AtomicLong requested;
      final AtomicReference<FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R>> inner;
      static final FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<Object> INNER_DISPOSED = new FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<>(
         null
      );
      Subscription upstream;
      volatile boolean done;
      volatile boolean cancelled;
      long emitted;

      SwitchMapMaybeSubscriber(Subscriber<? super R> downstream, Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayErrors) {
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
         FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R> current = this.inner.get();
         if (current != null) {
            current.dispose();
         }

         MaybeSource<? extends R> ms;
         try {
            ms = Objects.requireNonNull((MaybeSource<? extends R>)this.mapper.apply(t), "The mapper returned a null MaybeSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.cancel();
            this.inner.getAndSet((FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R>)INNER_DISPOSED);
            this.onError(ex);
            return;
         }

         FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R> observer = new FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<>(
            this
         );

         while (true) {
            current = this.inner.get();
            if (current == INNER_DISPOSED) {
               break;
            }

            if (this.inner.compareAndSet(current, observer)) {
               ms.subscribe(observer);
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
         FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R> current = this.inner
            .getAndSet((FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R>)INNER_DISPOSED);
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

      void innerError(FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R> sender, Throwable ex) {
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

      void innerComplete(FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R> sender) {
         if (this.inner.compareAndSet(sender, null)) {
            this.drain();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super R> downstream = this.downstream;
            AtomicThrowable errors = this.errors;
            AtomicReference<FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R>> inner = this.inner;
            AtomicLong requested = this.requested;
            long emitted = this.emitted;

            while (!this.cancelled) {
               if (errors.get() != null && !this.delayErrors) {
                  errors.tryTerminateConsumer(downstream);
                  return;
               }

               boolean d = this.done;
               FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber.SwitchMapMaybeObserver<R> current = inner.get();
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

      static final class SwitchMapMaybeObserver<R> extends AtomicReference<Disposable> implements MaybeObserver<R> {
         private static final long serialVersionUID = 8042919737683345351L;
         final FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber<?, R> parent;
         volatile R item;

         SwitchMapMaybeObserver(FlowableSwitchMapMaybe.SwitchMapMaybeSubscriber<?, R> parent) {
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

         @Override
         public void onComplete() {
            this.parent.innerComplete(this);
         }

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
