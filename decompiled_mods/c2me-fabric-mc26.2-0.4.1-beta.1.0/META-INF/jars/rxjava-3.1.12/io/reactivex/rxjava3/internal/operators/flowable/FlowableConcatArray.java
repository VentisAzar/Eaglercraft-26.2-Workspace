package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionArbiter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableConcatArray<T> extends Flowable<T> {
   final Publisher<? extends T>[] sources;
   final boolean delayError;

   public FlowableConcatArray(Publisher<? extends T>[] sources, boolean delayError) {
      this.sources = sources;
      this.delayError = delayError;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      FlowableConcatArray.ConcatArraySubscriber<T> parent = new FlowableConcatArray.ConcatArraySubscriber<>(this.sources, this.delayError, s);
      s.onSubscribe(parent);
      parent.onComplete();
   }

   static final class ConcatArraySubscriber<T> extends SubscriptionArbiter implements FlowableSubscriber<T> {
      private static final long serialVersionUID = -8158322871608889516L;
      final Subscriber<? super T> downstream;
      final Publisher<? extends T>[] sources;
      final boolean delayError;
      final AtomicInteger wip;
      int index;
      List<Throwable> errors;
      long produced;

      ConcatArraySubscriber(Publisher<? extends T>[] sources, boolean delayError, Subscriber<? super T> downstream) {
         super(false);
         this.downstream = downstream;
         this.sources = sources;
         this.delayError = delayError;
         this.wip = new AtomicInteger();
      }

      @Override
      public void onSubscribe(Subscription s) {
         this.setSubscription(s);
      }

      public void onNext(T t) {
         this.produced++;
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         if (this.delayError) {
            List<Throwable> list = this.errors;
            if (list == null) {
               list = new ArrayList<>(this.sources.length - this.index + 1);
               this.errors = list;
            }

            list.add(t);
            this.onComplete();
         } else {
            this.downstream.onError(t);
         }
      }

      public void onComplete() {
         if (this.wip.getAndIncrement() == 0) {
            Publisher<? extends T>[] sources = this.sources;
            int n = sources.length;
            int i = this.index;

            while (true) {
               if (i == n) {
                  List<Throwable> list = this.errors;
                  if (list != null) {
                     if (list.size() == 1) {
                        this.downstream.onError(list.get(0));
                     } else {
                        this.downstream.onError(new CompositeException(list));
                     }
                  } else {
                     this.downstream.onComplete();
                  }

                  return;
               }

               Publisher<? extends T> p = sources[i];
               if (p == null) {
                  Throwable ex = new NullPointerException("A Publisher entry is null");
                  if (!this.delayError) {
                     this.downstream.onError(ex);
                     return;
                  }

                  List<Throwable> list = this.errors;
                  if (list == null) {
                     list = new ArrayList<>(n - i + 1);
                     this.errors = list;
                  }

                  list.add(ex);
                  i++;
               } else {
                  long r = this.produced;
                  if (r != 0L) {
                     this.produced = 0L;
                     this.produced(r);
                  }

                  p.subscribe(this);
                  this.index = ++i;
                  if (this.wip.decrementAndGet() == 0) {
                     break;
                  }
               }
            }
         }
      }
   }
}
