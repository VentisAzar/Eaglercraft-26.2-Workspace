package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.BasicIntQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableFlattenIterable<T, R> extends AbstractFlowableWithUpstream<T, R> {
   final Function<? super T, ? extends Iterable<? extends R>> mapper;
   final int prefetch;

   public FlowableFlattenIterable(Flowable<T> source, Function<? super T, ? extends Iterable<? extends R>> mapper, int prefetch) {
      super(source);
      this.mapper = mapper;
      this.prefetch = prefetch;
   }

   @Override
   public void subscribeActual(Subscriber<? super R> s) {
      if (this.source instanceof Supplier) {
         T v;
         try {
            v = ((Supplier)this.source).get();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(ex, s);
            return;
         }

         if (v == null) {
            EmptySubscription.complete(s);
         } else {
            Iterator<? extends R> it;
            try {
               Iterable<? extends R> iterable = (Iterable<? extends R>)this.mapper.apply(v);
               it = iterable.iterator();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               EmptySubscription.error(ex, s);
               return;
            }

            FlowableFromIterable.subscribe(s, it);
         }
      } else {
         this.source.subscribe(new FlowableFlattenIterable.FlattenIterableSubscriber<>(s, this.mapper, this.prefetch));
      }
   }

   public static <T, R> Subscriber<T> subscribe(Subscriber<? super R> downstream, Function<? super T, ? extends Iterable<? extends R>> mapper, int prefetch) {
      return new FlowableFlattenIterable.FlattenIterableSubscriber<>(downstream, mapper, prefetch);
   }

   static final class FlattenIterableSubscriber<T, R> extends BasicIntQueueSubscription<R> implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -3096000382929934955L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Iterable<? extends R>> mapper;
      final int prefetch;
      final int limit;
      final AtomicLong requested;
      Subscription upstream;
      SimpleQueue<T> queue;
      volatile boolean done;
      volatile boolean cancelled;
      final AtomicReference<Throwable> error;
      Iterator<? extends R> current;
      int consumed;
      int fusionMode;

      FlattenIterableSubscriber(Subscriber<? super R> actual, Function<? super T, ? extends Iterable<? extends R>> mapper, int prefetch) {
         this.downstream = actual;
         this.mapper = mapper;
         this.prefetch = prefetch;
         this.limit = prefetch - (prefetch >> 2);
         this.error = new AtomicReference<>();
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> qs = (QueueSubscription<T>)s;
               int m = qs.requestFusion(3);
               if (m == 1) {
                  this.fusionMode = m;
                  this.queue = qs;
                  this.done = true;
                  this.downstream.onSubscribe(this);
                  return;
               }

               if (m == 2) {
                  this.fusionMode = m;
                  this.queue = qs;
                  this.downstream.onSubscribe(this);
                  s.request(this.prefetch);
                  return;
               }
            }

            this.queue = new SpscArrayQueue<>(this.prefetch);
            this.downstream.onSubscribe(this);
            s.request(this.prefetch);
         }
      }

      public void onNext(T t) {
         if (!this.done) {
            if (this.fusionMode == 0 && !this.queue.offer(t)) {
               this.onError(new QueueOverflowException());
            } else {
               this.drain();
            }
         }
      }

      public void onError(Throwable t) {
         if (!this.done && ExceptionHelper.addThrowable(this.error, t)) {
            this.done = true;
            this.drain();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.cancel();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            Subscriber<? super R> a = this.downstream;
            SimpleQueue<T> q = this.queue;
            boolean replenish = this.fusionMode != 1;
            int missed = 1;
            Iterator<? extends R> it = this.current;

            label127:
            while (true) {
               while (it == null) {
                  boolean d = this.done;

                  T t;
                  try {
                     t = q.poll();
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.upstream.cancel();
                     ExceptionHelper.addThrowable(this.error, ex);
                     Throwable e = ExceptionHelper.terminate(this.error);
                     this.current = null;
                     q.clear();
                     a.onError(e);
                     return;
                  }

                  boolean empty = t == null;
                  if (this.checkTerminated(d, empty, a, q)) {
                     return;
                  }

                  if (t == null) {
                     break;
                  }

                  boolean b;
                  try {
                     Iterable<? extends R> iterable = (Iterable<? extends R>)this.mapper.apply(t);
                     it = iterable.iterator();
                     b = it.hasNext();
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     this.upstream.cancel();
                     ExceptionHelper.addThrowable(this.error, ex);
                     Throwable emptyx = ExceptionHelper.terminate(this.error);
                     a.onError(emptyx);
                     return;
                  }

                  if (b) {
                     this.current = it;
                     break;
                  }

                  it = null;
                  this.consumedOne(replenish);
               }

               if (it != null) {
                  long r = this.requested.get();
                  long e = 0L;

                  while (true) {
                     if (e != r) {
                        if (this.checkTerminated(this.done, false, a, q)) {
                           return;
                        }

                        R v;
                        try {
                           v = Objects.requireNonNull((R)it.next(), "The iterator returned a null value");
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           this.current = null;
                           this.upstream.cancel();
                           ExceptionHelper.addThrowable(this.error, ex);
                           Throwable var22 = ExceptionHelper.terminate(this.error);
                           a.onError(var22);
                           return;
                        }

                        a.onNext(v);
                        if (this.checkTerminated(this.done, false, a, q)) {
                           return;
                        }

                        e++;

                        boolean b;
                        try {
                           b = it.hasNext();
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           this.current = null;
                           this.upstream.cancel();
                           ExceptionHelper.addThrowable(this.error, ex);
                           Throwable exx = ExceptionHelper.terminate(this.error);
                           a.onError(exx);
                           return;
                        }

                        if (b) {
                           continue;
                        }

                        this.consumedOne(replenish);
                        it = null;
                        this.current = null;
                     }

                     if (e == r) {
                        boolean d = this.done;
                        boolean empty = q.isEmpty() && it == null;
                        if (this.checkTerminated(d, empty, a, q)) {
                           return;
                        }
                     }

                     if (e != 0L && r != Long.MAX_VALUE) {
                        this.requested.addAndGet(-e);
                     }

                     if (it == null) {
                        continue label127;
                     }
                     break;
                  }
               }

               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }

      void consumedOne(boolean enabled) {
         if (enabled) {
            int c = this.consumed + 1;
            if (c == this.limit) {
               this.consumed = 0;
               this.upstream.request(c);
            } else {
               this.consumed = c;
            }
         }
      }

      boolean checkTerminated(boolean d, boolean empty, Subscriber<?> a, SimpleQueue<?> q) {
         if (this.cancelled) {
            this.current = null;
            q.clear();
            return true;
         }

         if (d) {
            Throwable ex = this.error.get();
            if (ex != null) {
               ex = ExceptionHelper.terminate(this.error);
               this.current = null;
               q.clear();
               a.onError(ex);
               return true;
            }

            if (empty) {
               a.onComplete();
               return true;
            }
         }

         return false;
      }

      @Override
      public void clear() {
         this.current = null;
         this.queue.clear();
      }

      @Override
      public boolean isEmpty() {
         return this.current == null && this.queue.isEmpty();
      }

      @Nullable
      @Override
      public R poll() throws Throwable {
         Iterator<? extends R> it;
         for (it = this.current; it == null; it = null) {
            T v = this.queue.poll();
            if (v == null) {
               return null;
            }

            it = this.mapper.apply(v).iterator();
            if (it.hasNext()) {
               this.current = it;
               break;
            }
         }

         R r = Objects.requireNonNull((R)it.next(), "The iterator returned a null value");
         if (!it.hasNext()) {
            this.current = null;
         }

         return r;
      }

      @Override
      public int requestFusion(int requestedMode) {
         return (requestedMode & 1) != 0 && this.fusionMode == 1 ? 1 : 0;
      }
   }
}
