package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableSubscribeOn<T> extends AbstractFlowableWithUpstream<T, T> {
   final Scheduler scheduler;
   final boolean nonScheduledRequests;

   public FlowableSubscribeOn(Flowable<T> source, Scheduler scheduler, boolean nonScheduledRequests) {
      super(source);
      this.scheduler = scheduler;
      this.nonScheduledRequests = nonScheduledRequests;
   }

   @Override
   public void subscribeActual(final Subscriber<? super T> s) {
      Scheduler.Worker w = this.scheduler.createWorker();
      FlowableSubscribeOn.SubscribeOnSubscriber<T> sos = new FlowableSubscribeOn.SubscribeOnSubscriber<>(s, w, this.source, this.nonScheduledRequests);
      s.onSubscribe(sos);
      w.schedule(sos);
   }

   static final class SubscribeOnSubscriber<T> extends AtomicReference<Thread> implements FlowableSubscriber<T>, Subscription, Runnable {
      private static final long serialVersionUID = 8094547886072529208L;
      final Subscriber<? super T> downstream;
      final Scheduler.Worker worker;
      final AtomicReference<Subscription> upstream;
      final AtomicLong requested;
      final boolean nonScheduledRequests;
      Publisher<T> source;

      SubscribeOnSubscriber(Subscriber<? super T> actual, Scheduler.Worker worker, Publisher<T> source, boolean requestOn) {
         this.downstream = actual;
         this.worker = worker;
         this.source = source;
         this.upstream = new AtomicReference<>();
         this.requested = new AtomicLong();
         this.nonScheduledRequests = !requestOn;
      }

      @Override
      public void run() {
         this.lazySet(Thread.currentThread());
         Publisher<T> src = this.source;
         this.source = null;
         src.subscribe(this);
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.setOnce(this.upstream, s)) {
            long r = this.requested.getAndSet(0L);
            if (r != 0L) {
               this.requestUpstream(r, s);
            }
         }
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         this.downstream.onError(t);
         this.worker.dispose();
      }

      public void onComplete() {
         this.downstream.onComplete();
         this.worker.dispose();
      }

      public void request(final long n) {
         if (SubscriptionHelper.validate(n)) {
            Subscription s = this.upstream.get();
            if (s != null) {
               this.requestUpstream(n, s);
            } else {
               BackpressureHelper.add(this.requested, n);
               s = this.upstream.get();
               if (s != null) {
                  long r = this.requested.getAndSet(0L);
                  if (r != 0L) {
                     this.requestUpstream(r, s);
                  }
               }
            }
         }
      }

      void requestUpstream(final long n, final Subscription s) {
         if (!this.nonScheduledRequests && Thread.currentThread() != this.get()) {
            this.worker.schedule(new FlowableSubscribeOn.SubscribeOnSubscriber.Request(s, n));
         } else {
            s.request(n);
         }
      }

      public void cancel() {
         SubscriptionHelper.cancel(this.upstream);
         this.worker.dispose();
      }

      static final class Request implements Runnable {
         final Subscription upstream;
         final long n;

         Request(Subscription s, long n) {
            this.upstream = s;
            this.n = n;
         }

         @Override
         public void run() {
            this.upstream.request(this.n);
         }
      }
   }
}
