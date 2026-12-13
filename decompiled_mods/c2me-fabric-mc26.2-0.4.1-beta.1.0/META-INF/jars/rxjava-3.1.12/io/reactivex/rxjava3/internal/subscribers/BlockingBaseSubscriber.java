package io.reactivex.rxjava3.internal.subscribers;

import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BlockingHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import java.util.concurrent.CountDownLatch;
import org.reactivestreams.Subscription;

public abstract class BlockingBaseSubscriber<T> extends CountDownLatch implements FlowableSubscriber<T> {
   T value;
   Throwable error;
   Subscription upstream;
   volatile boolean cancelled;

   public BlockingBaseSubscriber() {
      super(1);
   }

   @Override
   public final void onSubscribe(Subscription s) {
      if (SubscriptionHelper.validate(this.upstream, s)) {
         this.upstream = s;
         if (!this.cancelled) {
            s.request(Long.MAX_VALUE);
            if (this.cancelled) {
               this.upstream = SubscriptionHelper.CANCELLED;
               s.cancel();
            }
         }
      }
   }

   public final void onComplete() {
      this.countDown();
   }

   public final T blockingGet() {
      if (this.getCount() != 0L) {
         try {
            BlockingHelper.verifyNonBlocking();
            this.await();
         } catch (InterruptedException ex) {
            Subscription s = this.upstream;
            this.upstream = SubscriptionHelper.CANCELLED;
            if (s != null) {
               s.cancel();
            }

            throw ExceptionHelper.wrapOrThrow(ex);
         }
      }

      Throwable e = this.error;
      if (e != null) {
         throw ExceptionHelper.wrapOrThrow(e);
      } else {
         return this.value;
      }
   }
}
