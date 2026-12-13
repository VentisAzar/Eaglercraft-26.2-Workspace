package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class MaybeConcatIterable<T> extends Flowable<T> {
   final Iterable<? extends MaybeSource<? extends T>> sources;

   public MaybeConcatIterable(Iterable<? extends MaybeSource<? extends T>> sources) {
      this.sources = sources;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      Iterator<? extends MaybeSource<? extends T>> it;
      try {
         it = Objects.requireNonNull(this.sources.iterator(), "The sources Iterable returned a null Iterator");
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptySubscription.error(ex, s);
         return;
      }

      MaybeConcatIterable.ConcatMaybeObserver<T> parent = new MaybeConcatIterable.ConcatMaybeObserver<>(s, it);
      s.onSubscribe(parent);
      parent.drain();
   }

   static final class ConcatMaybeObserver<T> extends AtomicInteger implements MaybeObserver<T>, Subscription {
      private static final long serialVersionUID = 3520831347801429610L;
      final Subscriber<? super T> downstream;
      final AtomicLong requested;
      final AtomicReference<Object> current;
      final SequentialDisposable disposables;
      final Iterator<? extends MaybeSource<? extends T>> sources;
      long produced;

      ConcatMaybeObserver(Subscriber<? super T> actual, Iterator<? extends MaybeSource<? extends T>> sources) {
         this.downstream = actual;
         this.sources = sources;
         this.requested = new AtomicLong();
         this.disposables = new SequentialDisposable();
         this.current = new AtomicReference<>(NotificationLite.COMPLETE);
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.disposables.dispose();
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
         this.downstream.onError(e);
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
                     boolean b;
                     try {
                        b = this.sources.hasNext();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        a.onError(ex);
                        return;
                     }

                     if (b) {
                        MaybeSource<? extends T> source;
                        try {
                           source = Objects.requireNonNull((MaybeSource<? extends T>)this.sources.next(), "The source Iterator returned a null MaybeSource");
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           a.onError(ex);
                           return;
                        }

                        source.subscribe(this);
                     } else {
                        a.onComplete();
                     }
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
