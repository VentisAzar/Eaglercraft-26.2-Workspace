package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public final class FlowableSwitchMapCompletable<T> extends Completable {
   final Flowable<T> source;
   final Function<? super T, ? extends CompletableSource> mapper;
   final boolean delayErrors;

   public FlowableSwitchMapCompletable(Flowable<T> source, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      this.source.subscribe(new FlowableSwitchMapCompletable.SwitchMapCompletableObserver<>(observer, this.mapper, this.delayErrors));
   }

   static final class SwitchMapCompletableObserver<T> implements FlowableSubscriber<T>, Disposable {
      final CompletableObserver downstream;
      final Function<? super T, ? extends CompletableSource> mapper;
      final boolean delayErrors;
      final AtomicThrowable errors;
      final AtomicReference<FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver> inner;
      static final FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver INNER_DISPOSED = new FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver(
         null
      );
      volatile boolean done;
      Subscription upstream;

      SwitchMapCompletableObserver(CompletableObserver downstream, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors) {
         this.downstream = downstream;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.errors = new AtomicThrowable();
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
         CompletableSource c;
         try {
            c = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null CompletableSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.cancel();
            this.onError(ex);
            return;
         }

         FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver o = new FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver(
            this
         );

         while (true) {
            FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver current = this.inner.get();
            if (current == INNER_DISPOSED) {
               break;
            }

            if (this.inner.compareAndSet(current, o)) {
               if (current != null) {
                  current.dispose();
               }

               c.subscribe(o);
               break;
            }
         }
      }

      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            if (this.delayErrors) {
               this.onComplete();
            } else {
               this.disposeInner();
               this.errors.tryTerminateConsumer(this.downstream);
            }
         }
      }

      public void onComplete() {
         this.done = true;
         if (this.inner.get() == null) {
            this.errors.tryTerminateConsumer(this.downstream);
         }
      }

      void disposeInner() {
         FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver o = this.inner.getAndSet(INNER_DISPOSED);
         if (o != null && o != INNER_DISPOSED) {
            o.dispose();
         }
      }

      @Override
      public void dispose() {
         this.upstream.cancel();
         this.disposeInner();
         this.errors.tryTerminateAndReport();
      }

      @Override
      public boolean isDisposed() {
         return this.inner.get() == INNER_DISPOSED;
      }

      void innerError(FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver sender, Throwable error) {
         if (this.inner.compareAndSet(sender, null)) {
            if (this.errors.tryAddThrowableOrReport(error)) {
               if (this.delayErrors) {
                  if (this.done) {
                     this.errors.tryTerminateConsumer(this.downstream);
                  }
               } else {
                  this.upstream.cancel();
                  this.disposeInner();
                  this.errors.tryTerminateConsumer(this.downstream);
               }
            }
         } else {
            RxJavaPlugins.onError(error);
         }
      }

      void innerComplete(FlowableSwitchMapCompletable.SwitchMapCompletableObserver.SwitchMapInnerObserver sender) {
         if (this.inner.compareAndSet(sender, null) && this.done) {
            this.errors.tryTerminateConsumer(this.downstream);
         }
      }

      static final class SwitchMapInnerObserver extends AtomicReference<Disposable> implements CompletableObserver {
         private static final long serialVersionUID = -8003404460084760287L;
         final FlowableSwitchMapCompletable.SwitchMapCompletableObserver<?> parent;

         SwitchMapInnerObserver(FlowableSwitchMapCompletable.SwitchMapCompletableObserver<?> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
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
