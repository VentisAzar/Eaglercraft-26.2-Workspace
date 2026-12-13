package io.reactivex.rxjava3.processors;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class PublishProcessor<T> extends FlowableProcessor<T> {
   static final PublishProcessor.PublishSubscription[] TERMINATED = new PublishProcessor.PublishSubscription[0];
   static final PublishProcessor.PublishSubscription[] EMPTY = new PublishProcessor.PublishSubscription[0];
   final AtomicReference<PublishProcessor.PublishSubscription<T>[]> subscribers = new AtomicReference<>(EMPTY);
   Throwable error;

   @CheckReturnValue
   @NonNull
   public static <T> PublishProcessor<T> create() {
      return new PublishProcessor<>();
   }

   PublishProcessor() {
   }

   @Override
   protected void subscribeActual(@NonNull Subscriber<? super T> t) {
      PublishProcessor.PublishSubscription<T> ps = new PublishProcessor.PublishSubscription<>(t, this);
      t.onSubscribe(ps);
      if (this.add(ps)) {
         if (ps.isCancelled()) {
            this.remove(ps);
         }
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            t.onError(ex);
         } else {
            t.onComplete();
         }
      }
   }

   boolean add(PublishProcessor.PublishSubscription<T> ps) {
      PublishProcessor.PublishSubscription<T>[] a;
      PublishProcessor.PublishSubscription<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new PublishProcessor.PublishSubscription[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = ps;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(PublishProcessor.PublishSubscription<T> ps) {
      while (true) {
         PublishProcessor.PublishSubscription<T>[] a = this.subscribers.get();
         if (a != TERMINATED && a != EMPTY) {
            int n = a.length;
            int j = -1;

            for (int i = 0; i < n; i++) {
               if (a[i] == ps) {
                  j = i;
                  break;
               }
            }

            if (j < 0) {
               return;
            }

            PublishProcessor.PublishSubscription<T>[] b;
            if (n == 1) {
               b = EMPTY;
            } else {
               b = new PublishProcessor.PublishSubscription[n - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, n - j - 1);
            }

            if (!this.subscribers.compareAndSet(a, b)) {
               continue;
            }

            return;
         }

         return;
      }
   }

   @Override
   public void onSubscribe(@NonNull Subscription s) {
      if (this.subscribers.get() == TERMINATED) {
         s.cancel();
      } else {
         s.request(Long.MAX_VALUE);
      }
   }

   public void onNext(@NonNull T t) {
      ExceptionHelper.nullCheck(t, "onNext called with a null value.");

      for (PublishProcessor.PublishSubscription<T> s : this.subscribers.get()) {
         s.onNext(t);
      }
   }

   public void onError(@NonNull Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (this.subscribers.get() == TERMINATED) {
         RxJavaPlugins.onError(t);
      } else {
         this.error = t;

         for (PublishProcessor.PublishSubscription<T> s : this.subscribers.getAndSet(TERMINATED)) {
            s.onError(t);
         }
      }
   }

   public void onComplete() {
      if (this.subscribers.get() != TERMINATED) {
         for (PublishProcessor.PublishSubscription<T> s : this.subscribers.getAndSet(TERMINATED)) {
            s.onComplete();
         }
      }
   }

   @CheckReturnValue
   public boolean offer(@NonNull T t) {
      ExceptionHelper.nullCheck(t, "offer called with a null value.");
      PublishProcessor.PublishSubscription<T>[] array = this.subscribers.get();

      for (PublishProcessor.PublishSubscription<T> s : array) {
         if (s.isFull()) {
            return false;
         }
      }

      for (PublishProcessor.PublishSubscription<T> s : array) {
         s.onNext(t);
      }

      return true;
   }

   @CheckReturnValue
   @Override
   public boolean hasSubscribers() {
      return ((PublishProcessor.PublishSubscription[])this.subscribers.get()).length != 0;
   }

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      return this.subscribers.get() == TERMINATED ? this.error : null;
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      return this.subscribers.get() == TERMINATED && this.error != null;
   }

   @CheckReturnValue
   @Override
   public boolean hasComplete() {
      return this.subscribers.get() == TERMINATED && this.error == null;
   }

   static final class PublishSubscription<T> extends AtomicLong implements Subscription {
      private static final long serialVersionUID = 3562861878281475070L;
      final Subscriber<? super T> downstream;
      final PublishProcessor<T> parent;

      PublishSubscription(Subscriber<? super T> actual, PublishProcessor<T> parent) {
         this.downstream = actual;
         this.parent = parent;
      }

      public void onNext(T t) {
         long r = this.get();
         if (r != Long.MIN_VALUE) {
            if (r != 0L) {
               this.downstream.onNext(t);
               BackpressureHelper.producedCancel(this, 1L);
            } else {
               this.cancel();
               this.downstream.onError(MissingBackpressureException.createDefault());
            }
         }
      }

      public void onError(Throwable t) {
         if (this.get() != Long.MIN_VALUE) {
            this.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.get() != Long.MIN_VALUE) {
            this.downstream.onComplete();
         }
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.addCancel(this, n);
         }
      }

      public void cancel() {
         if (this.getAndSet(Long.MIN_VALUE) != Long.MIN_VALUE) {
            this.parent.remove(this);
         }
      }

      public boolean isCancelled() {
         return this.get() == Long.MIN_VALUE;
      }

      boolean isFull() {
         return this.get() == 0L;
      }
   }
}
