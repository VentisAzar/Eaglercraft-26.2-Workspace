package io.reactivex.rxjava3.processors;

import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class AsyncProcessor<T> extends FlowableProcessor<T> {
   static final AsyncProcessor.AsyncSubscription[] EMPTY = new AsyncProcessor.AsyncSubscription[0];
   static final AsyncProcessor.AsyncSubscription[] TERMINATED = new AsyncProcessor.AsyncSubscription[0];
   final AtomicReference<AsyncProcessor.AsyncSubscription<T>[]> subscribers = new AtomicReference<>(EMPTY);
   Throwable error;
   T value;

   @CheckReturnValue
   @NonNull
   public static <T> AsyncProcessor<T> create() {
      return new AsyncProcessor<>();
   }

   AsyncProcessor() {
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
      if (this.subscribers.get() != TERMINATED) {
         this.value = t;
      }
   }

   public void onError(@NonNull Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (this.subscribers.get() == TERMINATED) {
         RxJavaPlugins.onError(t);
      } else {
         this.value = null;
         this.error = t;

         for (AsyncProcessor.AsyncSubscription<T> as : this.subscribers.getAndSet(TERMINATED)) {
            as.onError(t);
         }
      }
   }

   public void onComplete() {
      if (this.subscribers.get() != TERMINATED) {
         T v = this.value;
         AsyncProcessor.AsyncSubscription<T>[] array = this.subscribers.getAndSet(TERMINATED);
         if (v == null) {
            for (AsyncProcessor.AsyncSubscription<T> as : array) {
               as.onComplete();
            }
         } else {
            for (AsyncProcessor.AsyncSubscription<T> as : array) {
               as.complete(v);
            }
         }
      }
   }

   @CheckReturnValue
   @Override
   public boolean hasSubscribers() {
      return ((AsyncProcessor.AsyncSubscription[])this.subscribers.get()).length != 0;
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

   @CheckReturnValue
   @Nullable
   @Override
   public Throwable getThrowable() {
      return this.subscribers.get() == TERMINATED ? this.error : null;
   }

   @Override
   protected void subscribeActual(@NonNull Subscriber<? super T> s) {
      AsyncProcessor.AsyncSubscription<T> as = new AsyncProcessor.AsyncSubscription<>(s, this);
      s.onSubscribe(as);
      if (this.add(as)) {
         if (as.isCancelled()) {
            this.remove(as);
         }
      } else {
         Throwable ex = this.error;
         if (ex != null) {
            s.onError(ex);
         } else {
            T v = this.value;
            if (v != null) {
               as.complete(v);
            } else {
               as.onComplete();
            }
         }
      }
   }

   boolean add(AsyncProcessor.AsyncSubscription<T> ps) {
      AsyncProcessor.AsyncSubscription<T>[] a;
      AsyncProcessor.AsyncSubscription<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new AsyncProcessor.AsyncSubscription[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = ps;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(AsyncProcessor.AsyncSubscription<T> ps) {
      AsyncProcessor.AsyncSubscription<T>[] a;
      AsyncProcessor.AsyncSubscription<T>[] b;
      do {
         a = this.subscribers.get();
         int n = a.length;
         if (n == 0) {
            return;
         }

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

         if (n == 1) {
            b = EMPTY;
         } else {
            b = new AsyncProcessor.AsyncSubscription[n - 1];
            System.arraycopy(a, 0, b, 0, j);
            System.arraycopy(a, j + 1, b, j, n - j - 1);
         }
      } while (!this.subscribers.compareAndSet(a, b));
   }

   @CheckReturnValue
   public boolean hasValue() {
      return this.subscribers.get() == TERMINATED && this.value != null;
   }

   @CheckReturnValue
   @Nullable
   public T getValue() {
      return this.subscribers.get() == TERMINATED ? this.value : null;
   }

   static final class AsyncSubscription<T> extends DeferredScalarSubscription<T> {
      private static final long serialVersionUID = 5629876084736248016L;
      final AsyncProcessor<T> parent;

      AsyncSubscription(Subscriber<? super T> actual, AsyncProcessor<T> parent) {
         super(actual);
         this.parent = parent;
      }

      @Override
      public void cancel() {
         if (super.tryCancel()) {
            this.parent.remove(this);
         }
      }

      void onComplete() {
         if (!this.isCancelled()) {
            this.downstream.onComplete();
         }
      }

      void onError(Throwable t) {
         if (this.isCancelled()) {
            RxJavaPlugins.onError(t);
         } else {
            this.downstream.onError(t);
         }
      }
   }
}
