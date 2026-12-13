package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public final class BlockingSubscriber<T> extends AtomicReference<Subscription> implements FlowableSubscriber<T>, Subscription {
   private static final long serialVersionUID = -4875965440900746268L;
   public static final Object TERMINATED = new Object();
   final Queue<Object> queue;

   public BlockingSubscriber(Queue<Object> queue) {
      this.queue = queue;
   }

   @Override
   public void onSubscribe(Subscription s) {
      if (SubscriptionHelper.setOnce(this, s)) {
         this.queue.offer(NotificationLite.subscription(this));
      }
   }

   public void onNext(T t) {
      this.queue.offer(NotificationLite.next(t));
   }

   public void onError(Throwable t) {
      this.queue.offer(NotificationLite.error(t));
   }

   public void onComplete() {
      this.queue.offer(NotificationLite.complete());
   }

   public void request(long n) {
      this.get().request(n);
   }

   public void cancel() {
      if (SubscriptionHelper.cancel(this)) {
         this.queue.offer(TERMINATED);
      }
   }

   public boolean isCancelled() {
      return this.get() == SubscriptionHelper.CANCELLED;
   }
}
