package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiPredicate;
import io.reactivex.rxjava3.internal.fuseable.FuseToFlowable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;

public final class FlowableSequenceEqualSingle<T> extends Single<Boolean> implements FuseToFlowable<Boolean> {
   final Publisher<? extends T> first;
   final Publisher<? extends T> second;
   final BiPredicate<? super T, ? super T> comparer;
   final int prefetch;

   public FlowableSequenceEqualSingle(Publisher<? extends T> first, Publisher<? extends T> second, BiPredicate<? super T, ? super T> comparer, int prefetch) {
      this.first = first;
      this.second = second;
      this.comparer = comparer;
      this.prefetch = prefetch;
   }

   @Override
   public void subscribeActual(SingleObserver<? super Boolean> observer) {
      FlowableSequenceEqualSingle.EqualCoordinator<T> parent = new FlowableSequenceEqualSingle.EqualCoordinator<>(observer, this.prefetch, this.comparer);
      observer.onSubscribe(parent);
      parent.subscribe(this.first, this.second);
   }

   @Override
   public Flowable<Boolean> fuseToFlowable() {
      return RxJavaPlugins.onAssembly(new FlowableSequenceEqual<>(this.first, this.second, this.comparer, this.prefetch));
   }

   static final class EqualCoordinator<T> extends AtomicInteger implements Disposable, FlowableSequenceEqual.EqualCoordinatorHelper {
      private static final long serialVersionUID = -6178010334400373240L;
      final SingleObserver<? super Boolean> downstream;
      final BiPredicate<? super T, ? super T> comparer;
      final FlowableSequenceEqual.EqualSubscriber<T> first;
      final FlowableSequenceEqual.EqualSubscriber<T> second;
      final AtomicThrowable errors;
      T v1;
      T v2;

      EqualCoordinator(SingleObserver<? super Boolean> actual, int prefetch, BiPredicate<? super T, ? super T> comparer) {
         this.downstream = actual;
         this.comparer = comparer;
         this.first = new FlowableSequenceEqual.EqualSubscriber<>(this, prefetch);
         this.second = new FlowableSequenceEqual.EqualSubscriber<>(this, prefetch);
         this.errors = new AtomicThrowable();
      }

      void subscribe(Publisher<? extends T> source1, Publisher<? extends T> source2) {
         source1.subscribe(this.first);
         source2.subscribe(this.second);
      }

      @Override
      public void dispose() {
         this.first.cancel();
         this.second.cancel();
         this.errors.tryTerminateAndReport();
         if (this.getAndIncrement() == 0) {
            this.first.clear();
            this.second.clear();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.first.get() == SubscriptionHelper.CANCELLED;
      }

      void cancelAndClear() {
         this.first.cancel();
         this.first.clear();
         this.second.cancel();
         this.second.clear();
      }

      @Override
      public void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;

            do {
               SimpleQueue<T> q1 = this.first.queue;
               SimpleQueue<T> q2 = this.second.queue;
               if (q1 != null && q2 != null) {
                  while (true) {
                     if (this.isDisposed()) {
                        this.first.clear();
                        this.second.clear();
                        return;
                     }

                     Throwable ex = this.errors.get();
                     if (ex != null) {
                        this.cancelAndClear();
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }

                     boolean d1 = this.first.done;
                     T a = this.v1;
                     if (a == null) {
                        try {
                           a = q1.poll();
                        } catch (Throwable exc) {
                           Exceptions.throwIfFatal(exc);
                           this.cancelAndClear();
                           this.errors.tryAddThrowableOrReport(exc);
                           this.errors.tryTerminateConsumer(this.downstream);
                           return;
                        }

                        this.v1 = a;
                     }

                     boolean e1 = a == null;
                     boolean d2 = this.second.done;
                     T b = this.v2;
                     if (b == null) {
                        try {
                           b = q2.poll();
                        } catch (Throwable exc) {
                           Exceptions.throwIfFatal(exc);
                           this.cancelAndClear();
                           this.errors.tryAddThrowableOrReport(exc);
                           this.errors.tryTerminateConsumer(this.downstream);
                           return;
                        }

                        this.v2 = b;
                     }

                     boolean e2 = b == null;
                     if (d1 && d2 && e1 && e2) {
                        this.downstream.onSuccess(true);
                        return;
                     }

                     if (d1 && d2 && e1 != e2) {
                        this.cancelAndClear();
                        this.downstream.onSuccess(false);
                        return;
                     }

                     if (e1 || e2) {
                        break;
                     }

                     boolean c;
                     try {
                        c = this.comparer.test(a, b);
                     } catch (Throwable exc) {
                        Exceptions.throwIfFatal(exc);
                        this.cancelAndClear();
                        this.errors.tryAddThrowableOrReport(exc);
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }

                     if (!c) {
                        this.cancelAndClear();
                        this.downstream.onSuccess(false);
                        return;
                     }

                     this.v1 = null;
                     this.v2 = null;
                     this.first.request();
                     this.second.request();
                  }
               } else {
                  if (this.isDisposed()) {
                     this.first.clear();
                     this.second.clear();
                     return;
                  }

                  Throwable ex = this.errors.get();
                  if (ex != null) {
                     this.cancelAndClear();
                     this.errors.tryTerminateConsumer(this.downstream);
                     return;
                  }
               }

               missed = this.addAndGet(-missed);
            } while (missed != 0);
         }
      }

      @Override
      public void innerError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            this.drain();
         }
      }
   }
}
