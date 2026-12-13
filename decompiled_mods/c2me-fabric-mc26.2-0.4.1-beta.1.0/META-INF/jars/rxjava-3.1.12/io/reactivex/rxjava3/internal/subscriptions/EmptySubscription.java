package io.reactivex.rxjava3.internal.subscriptions;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.operators.QueueSubscription;
import org.reactivestreams.Subscriber;

public enum EmptySubscription implements QueueSubscription<Object> {
   INSTANCE;

   public void request(long n) {
      SubscriptionHelper.validate(n);
   }

   public void cancel() {
   }

   @Override
   public String toString() {
      return "EmptySubscription";
   }

   public static void error(Throwable e, Subscriber<?> s) {
      s.onSubscribe(INSTANCE);
      s.onError(e);
   }

   public static void complete(Subscriber<?> s) {
      s.onSubscribe(INSTANCE);
      s.onComplete();
   }

   @Nullable
   @Override
   public Object poll() {
      return null;
   }

   @Override
   public boolean isEmpty() {
      return true;
   }

   @Override
   public void clear() {
   }

   @Override
   public int requestFusion(int mode) {
      return mode & 2;
   }

   @Override
   public boolean offer(Object value) {
      throw new UnsupportedOperationException("Should not be called!");
   }

   @Override
   public boolean offer(Object v1, Object v2) {
      throw new UnsupportedOperationException("Should not be called!");
   }
}
