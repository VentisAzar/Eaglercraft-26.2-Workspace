package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;

public final class MaybeFlatMapIterableFlowable<T, R> extends Flowable<R> {
   final MaybeSource<T> source;
   final Function<? super T, ? extends Iterable<? extends R>> mapper;

   public MaybeFlatMapIterableFlowable(MaybeSource<T> source, Function<? super T, ? extends Iterable<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      this.source.subscribe(new MaybeFlatMapIterableFlowable.FlatMapIterableObserver<>(s, this.mapper));
   }

   static final class FlatMapIterableObserver<T, R> extends BasicIntQueueSubscription<R> implements MaybeObserver<T> {
      private static final long serialVersionUID = -8938804753851907758L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Iterable<? extends R>> mapper;
      final AtomicLong requested;
      Disposable upstream;
      volatile Iterator<? extends R> it;
      volatile boolean cancelled;
      boolean outputFused;

      FlatMapIterableObserver(Subscriber<? super R> actual, Function<? super T, ? extends Iterable<? extends R>> mapper) {
         this.downstream = actual;
         this.mapper = mapper;
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onSuccess(T value) {
         Iterator<? extends R> iterator;
         boolean has;
         try {
            iterator = this.mapper.apply(value).iterator();
            has = iterator.hasNext();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.downstream.onError(ex);
            return;
         }

         if (!has) {
            this.downstream.onComplete();
         } else {
            this.it = iterator;
            this.drain();
         }
      }

      @Override
      public void onError(Throwable e) {
         this.upstream = DisposableHelper.DISPOSED;
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.dispose();
         this.upstream = DisposableHelper.DISPOSED;
      }

      void fastPath(Subscriber<? super R> a, Iterator<? extends R> iterator) {
         while (!this.cancelled) {
            R v;
            try {
               v = (R)iterator.next();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            a.onNext(v);
            if (this.cancelled) {
               return;
            }

            boolean b;
            try {
               b = iterator.hasNext();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (!b) {
               a.onComplete();
               return;
            }
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            Subscriber<? super R> a = this.downstream;
            Iterator<? extends R> iterator = this.it;
            if (this.outputFused && iterator != null) {
               a.onNext(null);
               a.onComplete();
            } else {
               int missed = 1;

               while (true) {
                  if (iterator != null) {
                     long r = this.requested.get();
                     if (r == Long.MAX_VALUE) {
                        this.fastPath(a, iterator);
                        return;
                     }

                     long e = 0L;

                     while (e != r) {
                        if (this.cancelled) {
                           return;
                        }

                        R v;
                        try {
                           v = Objects.requireNonNull((R)iterator.next(), "The iterator returned a null value");
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           a.onError(ex);
                           return;
                        }

                        a.onNext(v);
                        if (this.cancelled) {
                           return;
                        }

                        e++;

                        boolean b;
                        try {
                           b = iterator.hasNext();
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           a.onError(ex);
                           return;
                        }

                        if (!b) {
                           a.onComplete();
                           return;
                        }
                     }

                     if (e != 0L) {
                        BackpressureHelper.produced(this.requested, e);
                     }
                  }

                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }

                  if (iterator == null) {
                     iterator = this.it;
                  }
               }
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 2) != 0) {
            this.outputFused = true;
            return 2;
         } else {
            return 0;
         }
      }

      @Override
      public void clear() {
         this.it = null;
      }

      @Override
      public boolean isEmpty() {
         return this.it == null;
      }

      @Nullable
      @Override
      public R poll() {
         Iterator<? extends R> iterator = this.it;
         if (iterator != null) {
            R v = Objects.requireNonNull((R)iterator.next(), "The iterator returned a null value");
            if (!iterator.hasNext()) {
               this.it = null;
            }

            return v;
         } else {
            return null;
         }
      }
   }
}
