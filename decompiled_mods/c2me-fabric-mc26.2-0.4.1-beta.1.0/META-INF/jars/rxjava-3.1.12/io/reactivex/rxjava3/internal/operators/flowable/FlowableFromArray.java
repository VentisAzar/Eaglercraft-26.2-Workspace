package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.internal.subscriptions.BasicQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import java.util.Objects;
import org.reactivestreams.Subscriber;

public final class FlowableFromArray<T> extends Flowable<T> {
   final T[] array;

   public FlowableFromArray(T[] array) {
      this.array = array;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      if (s instanceof ConditionalSubscriber) {
         s.onSubscribe(new FlowableFromArray.ArrayConditionalSubscription((ConditionalSubscriber<? super T>)s, this.array));
      } else {
         s.onSubscribe(new FlowableFromArray.ArraySubscription(s, this.array));
      }
   }

   static final class ArrayConditionalSubscription<T> extends FlowableFromArray.BaseArraySubscription<T> {
      private static final long serialVersionUID = 2587302975077663557L;
      final ConditionalSubscriber<? super T> downstream;

      ArrayConditionalSubscription(ConditionalSubscriber<? super T> actual, T[] array) {
         super(array);
         this.downstream = actual;
      }

      @Override
      void fastPath() {
         T[] arr = this.array;
         int f = arr.length;
         ConditionalSubscriber<? super T> a = this.downstream;

         for (int i = this.index; i != f; i++) {
            if (this.cancelled) {
               return;
            }

            T t = arr[i];
            if (t == null) {
               a.onError(new NullPointerException("The element at index " + i + " is null"));
               return;
            }

            a.tryOnNext(t);
         }

         if (!this.cancelled) {
            a.onComplete();
         }
      }

      @Override
      void slowPath(long r) {
         long e = 0L;
         T[] arr = this.array;
         int f = arr.length;
         int i = this.index;
         ConditionalSubscriber<? super T> a = this.downstream;

         while (true) {
            while (e == r || i == f) {
               if (i == f) {
                  if (!this.cancelled) {
                     a.onComplete();
                  }

                  return;
               }

               r = this.get();
               if (e == r) {
                  this.index = i;
                  r = this.addAndGet(-e);
                  if (r == 0L) {
                     return;
                  }

                  e = 0L;
               }
            }

            if (this.cancelled) {
               return;
            }

            T t = arr[i];
            if (t == null) {
               a.onError(new NullPointerException("The element at index " + i + " is null"));
               return;
            }

            if (a.tryOnNext(t)) {
               e++;
            }

            i++;
         }
      }
   }

   static final class ArraySubscription<T> extends FlowableFromArray.BaseArraySubscription<T> {
      private static final long serialVersionUID = 2587302975077663557L;
      final Subscriber<? super T> downstream;

      ArraySubscription(Subscriber<? super T> actual, T[] array) {
         super(array);
         this.downstream = actual;
      }

      @Override
      void fastPath() {
         T[] arr = this.array;
         int f = arr.length;
         Subscriber<? super T> a = this.downstream;

         for (int i = this.index; i != f; i++) {
            if (this.cancelled) {
               return;
            }

            T t = arr[i];
            if (t == null) {
               a.onError(new NullPointerException("The element at index " + i + " is null"));
               return;
            }

            a.onNext(t);
         }

         if (!this.cancelled) {
            a.onComplete();
         }
      }

      @Override
      void slowPath(long r) {
         long e = 0L;
         T[] arr = this.array;
         int f = arr.length;
         int i = this.index;
         Subscriber<? super T> a = this.downstream;

         while (true) {
            while (e == r || i == f) {
               if (i == f) {
                  if (!this.cancelled) {
                     a.onComplete();
                  }

                  return;
               }

               r = this.get();
               if (e == r) {
                  this.index = i;
                  r = this.addAndGet(-e);
                  if (r == 0L) {
                     return;
                  }

                  e = 0L;
               }
            }

            if (this.cancelled) {
               return;
            }

            T t = arr[i];
            if (t == null) {
               a.onError(new NullPointerException("The element at index " + i + " is null"));
               return;
            }

            a.onNext(t);
            e++;
            i++;
         }
      }
   }

   abstract static class BaseArraySubscription<T> extends BasicQueueSubscription<T> {
      private static final long serialVersionUID = -2252972430506210021L;
      final T[] array;
      int index;
      volatile boolean cancelled;

      BaseArraySubscription(T[] array) {
         this.array = array;
      }

      @Override
      public final int requestFusion(int mode) {
         return mode & 1;
      }

      @Nullable
      @Override
      public final T poll() {
         int i = this.index;
         T[] arr = this.array;
         if (i == arr.length) {
            return null;
         }

         this.index = i + 1;
         return Objects.requireNonNull(arr[i], "array element is null");
      }

      @Override
      public final boolean isEmpty() {
         return this.index == this.array.length;
      }

      @Override
      public final void clear() {
         this.index = this.array.length;
      }

      public final void request(long n) {
         if (SubscriptionHelper.validate(n) && BackpressureHelper.add(this, n) == 0L) {
            if (n == Long.MAX_VALUE) {
               this.fastPath();
            } else {
               this.slowPath(n);
            }
         }
      }

      public final void cancel() {
         this.cancelled = true;
      }

      abstract void fastPath();

      abstract void slowPath(long r);
   }
}
