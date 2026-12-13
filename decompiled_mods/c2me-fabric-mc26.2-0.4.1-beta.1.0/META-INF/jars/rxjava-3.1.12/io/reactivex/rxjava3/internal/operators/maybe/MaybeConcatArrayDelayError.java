package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class MaybeConcatArrayDelayError<T> extends Flowable<T> {
   final MaybeSource<? extends T>[] sources;

   public MaybeConcatArrayDelayError(MaybeSource<? extends T>[] sources) {
      this.sources = sources;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      MaybeConcatArrayDelayError.ConcatMaybeObserver<T> parent = new MaybeConcatArrayDelayError.ConcatMaybeObserver<>(s, this.sources);
      s.onSubscribe(parent);
      parent.drain();
   }

   static final class ConcatMaybeObserver<T> extends AtomicInteger implements MaybeObserver<T>, Subscription {
      private static final long serialVersionUID = 3520831347801429610L;
      final Subscriber<? super T> downstream;
      final AtomicLong requested;
      final AtomicReference<Object> current;
      final SequentialDisposable disposables;
      final MaybeSource<? extends T>[] sources;
      final AtomicThrowable errors;
      int index;
      long produced;

      ConcatMaybeObserver(Subscriber<? super T> actual, MaybeSource<? extends T>[] sources) {
         this.downstream = actual;
         this.sources = sources;
         this.requested = new AtomicLong();
         this.disposables = new SequentialDisposable();
         this.current = new AtomicReference<>(NotificationLite.COMPLETE);
         this.errors = new AtomicThrowable();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.disposables.dispose();
         this.errors.tryTerminateAndReport();
      }

      @Override
      public void onSubscribe(Disposable d) {
         this.disposables.replace(d);
      }

      @Override
      public void onSuccess(T value) {
         this.current.lazySet(value);
         this.drain();
      }

      @Override
      public void onError(Throwable e) {
         this.current.lazySet(NotificationLite.COMPLETE);
         if (this.errors.tryAddThrowableOrReport(e)) {
            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.current.lazySet(NotificationLite.COMPLETE);
         this.drain();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            AtomicReference<Object> c = this.current;
            Subscriber<? super T> a = this.downstream;
            Disposable cancelled = this.disposables;

            while (!cancelled.isDisposed()) {
               Object o = c.get();
               if (o != null) {
                  boolean goNextSource;
                  if (o != NotificationLite.COMPLETE) {
                     long p = this.produced;
                     if (p != this.requested.get()) {
                        this.produced = p + 1L;
                        c.lazySet(null);
                        goNextSource = true;
                        a.onNext(o);
                     } else {
                        goNextSource = false;
                     }
                  } else {
                     goNextSource = true;
                     c.lazySet(null);
                  }

                  if (goNextSource && !cancelled.isDisposed()) {
                     int i = this.index;
                     if (i == this.sources.length) {
                        this.errors.tryTerminateConsumer(this.downstream);
                        return;
                     }

                     this.index = i + 1;
                     this.sources[i].subscribe(this);
                  }
               }

               if (this.decrementAndGet() == 0) {
                  return;
               }
            }

            c.lazySet(null);
         }
      }
   }
}
