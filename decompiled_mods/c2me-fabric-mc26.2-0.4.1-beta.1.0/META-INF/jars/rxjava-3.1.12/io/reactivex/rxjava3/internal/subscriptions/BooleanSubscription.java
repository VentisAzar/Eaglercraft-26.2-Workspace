package io.reactivex.rxjava3.internal.subscriptions;

import java.util.concurrent.atomic.AtomicBoolean;
import org.reactivestreams.Subscription;

public final class BooleanSubscription extends AtomicBoolean implements Subscription {
   private static final long serialVersionUID = -8127758972444290902L;

   public void request(long n) {
      SubscriptionHelper.validate(n);
   }

   public void cancel() {
      this.lazySet(true);
   }

   public boolean isCancelled() {
      return this.get();
   }

   @Override
   public String toString() {
      return "BooleanSubscription(cancelled=" + this.get() + ")";
   }
}
