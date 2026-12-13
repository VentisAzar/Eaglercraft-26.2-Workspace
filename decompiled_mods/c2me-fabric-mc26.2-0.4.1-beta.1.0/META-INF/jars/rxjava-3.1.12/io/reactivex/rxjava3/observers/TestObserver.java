package io.reactivex.rxjava3.observers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import java.util.concurrent.atomic.AtomicReference;

public class TestObserver<T>
   extends BaseTestConsumer<T, TestObserver<T>>
   implements Observer<T>,
   Disposable,
   MaybeObserver<T>,
   SingleObserver<T>,
   CompletableObserver {
   private final Observer<? super T> downstream;
   private final AtomicReference<Disposable> upstream = new AtomicReference<>();

   @NonNull
   public static <T> TestObserver<T> create() {
      return new TestObserver<>();
   }

   @NonNull
   public static <T> TestObserver<T> create(@NonNull Observer<? super T> delegate) {
      return new TestObserver<>(delegate);
   }

   public TestObserver() {
      this(TestObserver.EmptyObserver.INSTANCE);
   }

   public TestObserver(@NonNull Observer<? super T> downstream) {
      this.downstream = downstream;
   }

   @Override
   public void onSubscribe(@NonNull Disposable d) {
      this.lastThread = Thread.currentThread();
      if (d == null) {
         this.errors.add(new NullPointerException("onSubscribe received a null Subscription"));
      } else if (!this.upstream.compareAndSet(null, d)) {
         d.dispose();
         if (this.upstream.get() != DisposableHelper.DISPOSED) {
            this.errors.add(new IllegalStateException("onSubscribe received multiple subscriptions: " + d));
         }
      } else {
         this.downstream.onSubscribe(d);
      }
   }

   @Override
   public void onNext(@NonNull T t) {
      if (!this.checkSubscriptionOnce) {
         this.checkSubscriptionOnce = true;
         if (this.upstream.get() == null) {
            this.errors.add(new IllegalStateException("onSubscribe not called in proper order"));
         }
      }

      this.lastThread = Thread.currentThread();
      this.values.add(t);
      if (t == null) {
         this.errors.add(new NullPointerException("onNext received a null value"));
      }

      this.downstream.onNext(t);
   }

   @Override
   public void onError(@NonNull Throwable t) {
      if (!this.checkSubscriptionOnce) {
         this.checkSubscriptionOnce = true;
         if (this.upstream.get() == null) {
            this.errors.add(new IllegalStateException("onSubscribe not called in proper order"));
         }
      }

      try {
         this.lastThread = Thread.currentThread();
         if (t == null) {
            this.errors.add(new NullPointerException("onError received a null Throwable"));
         } else {
            this.errors.add(t);
         }

         this.downstream.onError(t);
      } finally {
         this.done.countDown();
      }
   }

   @Override
   public void onComplete() {
      if (!this.checkSubscriptionOnce) {
         this.checkSubscriptionOnce = true;
         if (this.upstream.get() == null) {
            this.errors.add(new IllegalStateException("onSubscribe not called in proper order"));
         }
      }

      try {
         this.lastThread = Thread.currentThread();
         this.completions++;
         this.downstream.onComplete();
      } finally {
         this.done.countDown();
      }
   }

   @Override
   public final void dispose() {
      DisposableHelper.dispose(this.upstream);
   }

   @Override
   public final boolean isDisposed() {
      return DisposableHelper.isDisposed(this.upstream.get());
   }

   public final boolean hasSubscription() {
      return this.upstream.get() != null;
   }

   @NonNull
   protected final TestObserver<T> assertSubscribed() {
      if (this.upstream.get() == null) {
         throw this.fail("Not subscribed!");
      } else {
         return this;
      }
   }

   @Override
   public void onSuccess(@NonNull T value) {
      this.onNext(value);
      this.onComplete();
   }

   enum EmptyObserver implements Observer<Object> {
      INSTANCE;

      @Override
      public void onSubscribe(Disposable d) {
      }

      @Override
      public void onNext(Object t) {
      }

      @Override
      public void onError(Throwable t) {
      }

      @Override
      public void onComplete() {
      }
   }
}
