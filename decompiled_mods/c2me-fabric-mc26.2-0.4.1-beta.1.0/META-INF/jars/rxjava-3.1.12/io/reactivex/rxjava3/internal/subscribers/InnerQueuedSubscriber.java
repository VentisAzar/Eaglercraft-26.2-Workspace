package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.QueueDrainHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public final class InnerQueuedSubscriber<T> extends AtomicReference<Subscription> implements FlowableSubscriber<T>, Subscription {
   private static final long serialVersionUID = 22876611072430776L;
   final InnerQueuedSubscriberSupport<T> parent;
   final int prefetch;
   final int limit;
   volatile SimpleQueue<T> queue;
   volatile boolean done;
   long produced;
   int fusionMode;

   public InnerQueuedSubscriber(InnerQueuedSubscriberSupport<T> parent, int prefetch) {
      this.parent = parent;
      this.prefetch = prefetch;
      this.limit = prefetch - (prefetch >> 2);
   }

   @Override
   public void onSubscribe(Subscription s) {
      if (SubscriptionHelper.setOnce(this, s)) {
         if (s instanceof QueueSubscription) {
            QueueSubscription<T> qs = (QueueSubscription<T>)s;
            int m = qs.requestFusion(3);
            if (m == 1) {
               this.fusionMode = m;
               this.queue = qs;
               this.done = true;
               this.parent.innerComplete(this);
               return;
            }

            if (m == 2) {
               this.fusionMode = m;
               this.queue = qs;
               QueueDrainHelper.request(s, this.prefetch);
               return;
            }
         }

         this.queue = QueueDrainHelper.createQueue(this.prefetch);
         QueueDrainHelper.request(s, this.prefetch);
      }
   }

   public void onNext(T t) {
      if (this.fusionMode == 0) {
         this.parent.innerNext(this, t);
      } else {
         this.parent.drain();
      }
   }

   public void onError(Throwable t) {
      this.parent.innerError(this, t);
   }

   public void onComplete() {
      this.parent.innerComplete(this);
   }

   public void request(long n) {
      if (this.fusionMode != 1) {
         long p = this.produced + n;
         if (p >= this.limit) {
            this.produced = 0L;
            this.get().request(p);
         } else {
            this.produced = p;
         }
      }
   }

   public void cancel() {
      SubscriptionHelper.cancel(this);
   }

   public boolean isDone() {
      return this.done;
   }

   public void setDone() {
      this.done = true;
   }

   public SimpleQueue<T> queue() {
      return this.queue;
   }
}
