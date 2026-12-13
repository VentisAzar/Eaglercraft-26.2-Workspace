package io.reactivex.rxjava3.processors;

import io.reactivex.rxjava3.annotations.BackpressureKind;
import io.reactivex.rxjava3.annotations.BackpressureSupport;
import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.SchedulerSupport;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

@BackpressureSupport(BackpressureKind.FULL)
@SchedulerSupport("none")
public final class MulticastProcessor<T> extends FlowableProcessor<T> {
   final AtomicInteger wip;
   final AtomicReference<Subscription> upstream;
   final AtomicReference<MulticastProcessor.MulticastSubscription<T>[]> subscribers;
   final int bufferSize;
   final int limit;
   final boolean refcount;
   volatile SimpleQueue<T> queue;
   volatile boolean done;
   volatile Throwable error;
   int consumed;
   int fusionMode;
   static final MulticastProcessor.MulticastSubscription[] EMPTY = new MulticastProcessor.MulticastSubscription[0];
   static final MulticastProcessor.MulticastSubscription[] TERMINATED = new MulticastProcessor.MulticastSubscription[0];

   @CheckReturnValue
   @NonNull
   public static <T> MulticastProcessor<T> create() {
      return new MulticastProcessor<>(bufferSize(), false);
   }

   @CheckReturnValue
   @NonNull
   public static <T> MulticastProcessor<T> create(boolean refCount) {
      return new MulticastProcessor<>(bufferSize(), refCount);
   }

   @CheckReturnValue
   @NonNull
   public static <T> MulticastProcessor<T> create(int bufferSize) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return new MulticastProcessor<>(bufferSize, false);
   }

   @CheckReturnValue
   @NonNull
   public static <T> MulticastProcessor<T> create(int bufferSize, boolean refCount) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return new MulticastProcessor<>(bufferSize, refCount);
   }

   MulticastProcessor(int bufferSize, boolean refCount) {
      this.bufferSize = bufferSize;
      this.limit = bufferSize - (bufferSize >> 2);
      this.wip = new AtomicInteger();
      this.subscribers = new AtomicReference<>(EMPTY);
      this.upstream = new AtomicReference<>();
      this.refcount = refCount;
   }

   public void start() {
      if (SubscriptionHelper.setOnce(this.upstream, EmptySubscription.INSTANCE)) {
         this.queue = new SpscArrayQueue<>(this.bufferSize);
      }
   }

   public void startUnbounded() {
      if (SubscriptionHelper.setOnce(this.upstream, EmptySubscription.INSTANCE)) {
         this.queue = new SpscLinkedArrayQueue<>(this.bufferSize);
      }
   }

   @Override
   public void onSubscribe(@NonNull Subscription s) {
      if (SubscriptionHelper.setOnce(this.upstream, s)) {
         if (s instanceof QueueSubscription) {
            QueueSubscription<T> qs = (QueueSubscription<T>)s;
            int m = qs.requestFusion(3);
            if (m == 1) {
               this.fusionMode = m;
               this.queue = qs;
               this.done = true;
               this.drain();
               return;
            }

            if (m == 2) {
               this.fusionMode = m;
               this.queue = qs;
               s.request(this.bufferSize);
               return;
            }
         }

         this.queue = new SpscArrayQueue<>(this.bufferSize);
         s.request(this.bufferSize);
      }
   }

   public void onNext(@NonNull T t) {
      if (!this.done) {
         if (this.fusionMode == 0) {
            ExceptionHelper.nullCheck(t, "onNext called with a null value.");
            if (!this.queue.offer(t)) {
               SubscriptionHelper.cancel(this.upstream);
               this.onError(MissingBackpressureException.createDefault());
               return;
            }
         }

         this.drain();
      }
   }

   @CheckReturnValue
   public boolean offer(@NonNull T t) {
      ExceptionHelper.nullCheck(t, "offer called with a null value.");
      if (this.done) {
         return false;
      }

      if (this.fusionMode == 0) {
         if (this.queue.offer(t)) {
            this.drain();
            return true;
         } else {
            return false;
         }
      } else {
         throw new IllegalStateException("offer() should not be called in fusion mode!");
      }
   }

   public void onError(@NonNull Throwable t) {
      ExceptionHelper.nullCheck(t, "onError called with a null Throwable.");
      if (!this.done) {
         this.error = t;
         this.done = true;
         this.drain();
      } else {
         RxJavaPlugins.onError(t);
      }
   }

   public void onComplete() {
      this.done = true;
      this.drain();
   }

   @CheckReturnValue
   @Override
   public boolean hasSubscribers() {
      return ((MulticastProcessor.MulticastSubscription[])this.subscribers.get()).length != 0;
   }

   @CheckReturnValue
   @Override
   public boolean hasThrowable() {
      return this.done && this.error != null;
   }

   @CheckReturnValue
   @Override
   public boolean hasComplete() {
      return this.done && this.error == null;
   }

   @CheckReturnValue
   @Override
   public Throwable getThrowable() {
      return this.done ? this.error : null;
   }

   @Override
   protected void subscribeActual(@NonNull Subscriber<? super T> s) {
      MulticastProcessor.MulticastSubscription<T> ms = new MulticastProcessor.MulticastSubscription<>(s, this);
      s.onSubscribe(ms);
      if (this.add(ms)) {
         if (ms.get() == Long.MIN_VALUE) {
            this.remove(ms);
         } else {
            this.drain();
         }
      } else {
         if (this.done) {
            Throwable ex = this.error;
            if (ex != null) {
               s.onError(ex);
               return;
            }
         }

         s.onComplete();
      }
   }

   boolean add(MulticastProcessor.MulticastSubscription<T> inner) {
      MulticastProcessor.MulticastSubscription<T>[] a;
      MulticastProcessor.MulticastSubscription<T>[] b;
      do {
         a = this.subscribers.get();
         if (a == TERMINATED) {
            return false;
         }

         int n = a.length;
         b = new MulticastProcessor.MulticastSubscription[n + 1];
         System.arraycopy(a, 0, b, 0, n);
         b[n] = inner;
      } while (!this.subscribers.compareAndSet(a, b));

      return true;
   }

   void remove(MulticastProcessor.MulticastSubscription<T> inner) {
      while (true) {
         MulticastProcessor.MulticastSubscription<T>[] a = this.subscribers.get();
         int n = a.length;
         if (n == 0) {
            return;
         }

         int j = -1;

         for (int i = 0; i < n; i++) {
            if (a[i] == inner) {
               j = i;
               break;
            }
         }

         if (j >= 0) {
            if (n == 1) {
               if (this.refcount) {
                  if (!this.subscribers.compareAndSet(a, TERMINATED)) {
                     continue;
                  }

                  SubscriptionHelper.cancel(this.upstream);
                  this.done = true;
               } else if (!this.subscribers.compareAndSet(a, EMPTY)) {
                  continue;
               }
            } else {
               MulticastProcessor.MulticastSubscription<T>[] b = new MulticastProcessor.MulticastSubscription[n - 1];
               System.arraycopy(a, 0, b, 0, j);
               System.arraycopy(a, j + 1, b, j, n - j - 1);
               if (!this.subscribers.compareAndSet(a, b)) {
                  continue;
               }
            }
         }

         return;
      }
   }

   void drain() {
      if (this.wip.getAndIncrement() == 0) {
         int missed = 1;
         AtomicReference<MulticastProcessor.MulticastSubscription<T>[]> subs = this.subscribers;
         int c = this.consumed;
         int lim = this.limit;
         int fm = this.fusionMode;

         while (true) {
            label145:
            while (true) {
               SimpleQueue<T> q = this.queue;
               if (q == null) {
                  break;
               }

               MulticastProcessor.MulticastSubscription<T>[] as = subs.get();
               int n = as.length;
               if (n == 0) {
                  break;
               }

               long r = -1L;

               for (MulticastProcessor.MulticastSubscription<T> a : as) {
                  long ra = a.get();
                  if (ra >= 0L) {
                     if (r == -1L) {
                        r = ra - a.emitted;
                     } else {
                        r = Math.min(r, ra - a.emitted);
                     }
                  }
               }

               while (r > 0L) {
                  MulticastProcessor.MulticastSubscription<T>[] bs = subs.get();
                  if (bs == TERMINATED) {
                     q.clear();
                     return;
                  }

                  if (as != bs) {
                     continue label145;
                  }

                  boolean d = this.done;

                  T v;
                  try {
                     v = q.poll();
                  } catch (Throwable ex) {
                     Exceptions.throwIfFatal(ex);
                     SubscriptionHelper.cancel(this.upstream);
                     d = true;
                     v = null;
                     this.error = ex;
                     this.done = true;
                  }

                  boolean empty = v == null;
                  if (d && empty) {
                     Throwable ex = this.error;
                     if (ex != null) {
                        for (MulticastProcessor.MulticastSubscription<T> inner : subs.getAndSet(TERMINATED)) {
                           inner.onError(ex);
                        }
                     } else {
                        for (MulticastProcessor.MulticastSubscription<T> inner : subs.getAndSet(TERMINATED)) {
                           inner.onComplete();
                        }
                     }

                     return;
                  }

                  if (empty) {
                     break;
                  }

                  for (MulticastProcessor.MulticastSubscription<T> inner : as) {
                     inner.onNext(v);
                  }

                  r--;
                  if (fm != 1) {
                     if (++c == lim) {
                        c = 0;
                        this.upstream.get().request(lim);
                     }
                  }
               }

               if (r != 0L) {
                  break;
               }

               MulticastProcessor.MulticastSubscription<T>[] bs = subs.get();
               if (bs == TERMINATED) {
                  q.clear();
                  return;
               }

               if (as == bs) {
                  if (this.done && q.isEmpty()) {
                     Throwable ex = this.error;
                     if (ex != null) {
                        for (MulticastProcessor.MulticastSubscription<T> inner : subs.getAndSet(TERMINATED)) {
                           inner.onError(ex);
                        }
                     } else {
                        for (MulticastProcessor.MulticastSubscription<T> inner : subs.getAndSet(TERMINATED)) {
                           inner.onComplete();
                        }
                     }

                     return;
                  }
                  break;
               }
            }

            this.consumed = c;
            missed = this.wip.addAndGet(-missed);
            if (missed == 0) {
               return;
            }
         }
      }
   }

   static final class MulticastSubscription<T> extends AtomicLong implements Subscription {
      private static final long serialVersionUID = -363282618957264509L;
      final Subscriber<? super T> downstream;
      final MulticastProcessor<T> parent;
      long emitted;

      MulticastSubscription(Subscriber<? super T> actual, MulticastProcessor<T> parent) {
         this.downstream = actual;
         this.parent = parent;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            long r = BackpressureHelper.addCancel(this, n);
            if (r != Long.MIN_VALUE && r != Long.MAX_VALUE) {
               this.parent.drain();
            }
         }
      }

      public void cancel() {
         if (this.getAndSet(Long.MIN_VALUE) != Long.MIN_VALUE) {
            this.parent.remove(this);
         }
      }

      void onNext(T t) {
         if (this.get() != Long.MIN_VALUE) {
            this.emitted++;
            this.downstream.onNext(t);
         }
      }

      void onError(Throwable t) {
         if (this.get() != Long.MIN_VALUE) {
            this.downstream.onError(t);
         }
      }

      void onComplete() {
         if (this.get() != Long.MIN_VALUE) {
            this.downstream.onComplete();
         }
      }
   }
}
