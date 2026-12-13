package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableFlatMapStream<T, R> extends Flowable<R> {
   final Flowable<T> source;
   final Function<? super T, ? extends Stream<? extends R>> mapper;
   final int prefetch;

   public FlowableFlatMapStream(Flowable<T> source, Function<? super T, ? extends Stream<? extends R>> mapper, int prefetch) {
      this.source = source;
      this.mapper = mapper;
      this.prefetch = prefetch;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      if (this.source instanceof Supplier) {
         Stream<? extends R> stream = null;

         try {
            T t = ((Supplier)this.source).get();
            if (t != null) {
               stream = Objects.requireNonNull((Stream<? extends R>)this.mapper.apply(t), "The mapper returned a null Stream");
            }
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(ex, s);
            return;
         }

         if (stream != null) {
            FlowableFromStream.subscribeStream(s, stream);
         } else {
            EmptySubscription.complete(s);
         }
      } else {
         this.source.subscribe(subscribe(s, this.mapper, this.prefetch));
      }
   }

   public static <T, R> Subscriber<T> subscribe(Subscriber<? super R> downstream, Function<? super T, ? extends Stream<? extends R>> mapper, int prefetch) {
      return new FlowableFlatMapStream.FlatMapStreamSubscriber<>(downstream, mapper, prefetch);
   }

   static final class FlatMapStreamSubscriber<T, R> extends AtomicInteger implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -5127032662980523968L;
      final Subscriber<? super R> downstream;
      final Function<? super T, ? extends Stream<? extends R>> mapper;
      final int prefetch;
      final AtomicLong requested;
      SimpleQueue<T> queue;
      Subscription upstream;
      Iterator<? extends R> currentIterator;
      AutoCloseable currentCloseable;
      volatile boolean cancelled;
      volatile boolean upstreamDone;
      final AtomicThrowable error;
      long emitted;
      int consumed;
      int sourceMode;

      FlatMapStreamSubscriber(Subscriber<? super R> downstream, Function<? super T, ? extends Stream<? extends R>> mapper, int prefetch) {
         this.downstream = downstream;
         this.mapper = mapper;
         this.prefetch = prefetch;
         this.requested = new AtomicLong();
         this.error = new AtomicThrowable();
      }

      @Override
      public void onSubscribe(@NonNull Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            if (s instanceof QueueSubscription) {
               QueueSubscription<T> qs = (QueueSubscription<T>)s;
               int m = qs.requestFusion(7);
               if (m == 1) {
                  this.sourceMode = m;
                  this.queue = qs;
                  this.upstreamDone = true;
                  this.downstream.onSubscribe(this);
                  return;
               }

               if (m == 2) {
                  this.sourceMode = m;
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
         if (this.sourceMode != 2 && !this.queue.offer(t)) {
            this.upstream.cancel();
            this.onError(new QueueOverflowException());
         } else {
            this.drain();
         }
      }

      public void onError(Throwable t) {
         if (this.error.compareAndSet(null, t)) {
            this.upstreamDone = true;
            this.drain();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         this.upstreamDone = true;
         this.drain();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
            this.drain();
         }
      }

      public void cancel() {
         this.cancelled = true;
         this.upstream.cancel();
         this.drain();
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super R> downstream = this.downstream;
            SimpleQueue<T> queue = this.queue;
            AtomicThrowable error = this.error;
            Iterator<? extends R> iterator = this.currentIterator;
            long requested = this.requested.get();
            long emitted = this.emitted;
            int limit = this.prefetch - (this.prefetch >> 2);
            boolean canRequest = this.sourceMode != 1;

            while (true) {
               if (this.cancelled) {
                  queue.clear();
                  this.clearCurrentSuppressCloseError();
               } else {
                  boolean isDone = this.upstreamDone;
                  if (error.get() != null) {
                     downstream.onError(error.get());
                     this.cancelled = true;
                     continue;
                  }

                  if (iterator == null) {
                     T t;
                     try {
                        t = queue.poll();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.trySignalError(downstream, ex);
                        continue;
                     }

                     boolean isEmpty = t == null;
                     if (isDone && isEmpty) {
                        downstream.onComplete();
                        this.cancelled = true;
                     } else if (!isEmpty) {
                        if (canRequest && ++this.consumed == limit) {
                           this.consumed = 0;
                           this.upstream.request(limit);
                        }

                        try {
                           Stream<? extends R> stream = Objects.requireNonNull((Stream<? extends R>)this.mapper.apply(t), "The mapper returned a null Stream");
                           iterator = stream.iterator();
                           if (iterator.hasNext()) {
                              this.currentIterator = iterator;
                              this.currentCloseable = stream;
                           } else {
                              iterator = null;
                           }
                        } catch (Throwable ex) {
                           Exceptions.throwIfFatal(ex);
                           this.trySignalError(downstream, ex);
                        }
                        continue;
                     }
                  }

                  if (iterator != null && emitted != requested) {
                     R item;
                     try {
                        item = Objects.requireNonNull((R)iterator.next(), "The Stream.Iterator returned a null value");
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.trySignalError(downstream, ex);
                        continue;
                     }

                     if (!this.cancelled) {
                        downstream.onNext(item);
                        emitted++;
                        if (!this.cancelled) {
                           try {
                              if (!iterator.hasNext()) {
                                 iterator = null;
                                 this.clearCurrentRethrowCloseError();
                              }
                           } catch (Throwable ex) {
                              Exceptions.throwIfFatal(ex);
                              this.trySignalError(downstream, ex);
                           }
                        }
                     }
                     continue;
                  }
               }

               this.emitted = emitted;
               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }

               requested = this.requested.get();
            }
         }
      }

      void clearCurrentRethrowCloseError() throws Throwable {
         this.currentIterator = null;
         AutoCloseable ac = this.currentCloseable;
         this.currentCloseable = null;
         if (ac != null) {
            ac.close();
         }
      }

      void clearCurrentSuppressCloseError() {
         try {
            this.clearCurrentRethrowCloseError();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }
      }

      void trySignalError(Subscriber<?> downstream, Throwable ex) {
         if (this.error.compareAndSet(null, ex)) {
            this.upstream.cancel();
            this.cancelled = true;
            downstream.onError(ex);
         } else {
            RxJavaPlugins.onError(ex);
         }
      }
   }
}
