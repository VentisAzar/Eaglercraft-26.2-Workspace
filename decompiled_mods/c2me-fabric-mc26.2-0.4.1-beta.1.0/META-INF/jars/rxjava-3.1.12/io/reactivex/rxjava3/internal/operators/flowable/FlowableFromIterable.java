package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.subscriptions.BasicQueueSubscription;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import java.util.Iterator;
import java.util.Objects;
import org.reactivestreams.Subscriber;

public final class FlowableFromIterable<T> extends Flowable<T> {
   final Iterable<? extends T> source;

   public FlowableFromIterable(Iterable<? extends T> source) {
      this.source = source;
   }

   @Override
   public void subscribeActual(Subscriber<? super T> s) {
      Iterator<? extends T> it;
      try {
         it = this.source.iterator();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, s);
         return;
      }

      subscribe(s, it);
   }

   public static <T> void subscribe(Subscriber<? super T> s, Iterator<? extends T> it) {
      boolean hasNext;
      try {
         hasNext = it.hasNext();
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         EmptySubscription.error(e, s);
         return;
      }

      if (!hasNext) {
         EmptySubscription.complete(s);
      } else {
         if (s instanceof ConditionalSubscriber) {
            s.onSubscribe(new FlowableFromIterable.IteratorConditionalSubscription<>((ConditionalSubscriber<? super T>)s, it));
         } else {
            s.onSubscribe(new FlowableFromIterable.IteratorSubscription<>(s, it));
         }
      }
   }

   abstract static class BaseRangeSubscription<T> extends BasicQueueSubscription<T> {
      private static final long serialVersionUID = -2252972430506210021L;
      Iterator<? extends T> iterator;
      volatile boolean cancelled;
      boolean once;

      BaseRangeSubscription(Iterator<? extends T> it) {
         this.iterator = it;
      }

      @Override
      public final int requestFusion(int mode) {
         return mode & 1;
      }

      @Nullable
      @Override
      public final T poll() {
         if (this.iterator == null) {
            return null;
         }

         if (!this.once) {
            this.once = true;
         } else if (!this.iterator.hasNext()) {
            return null;
         }

         return Objects.requireNonNull((T)this.iterator.next(), "Iterator.next() returned a null value");
      }

      @Override
      public final boolean isEmpty() {
         Iterator<? extends T> it = this.iterator;
         if (it != null) {
            if (!this.once || it.hasNext()) {
               return false;
            }

            this.clear();
         }

         return true;
      }

      @Override
      public final void clear() {
         this.iterator = null;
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

   static final class IteratorConditionalSubscription<T> extends FlowableFromIterable.BaseRangeSubscription<T> {
      private static final long serialVersionUID = -6022804456014692607L;
      final ConditionalSubscriber<? super T> downstream;

      IteratorConditionalSubscription(ConditionalSubscriber<? super T> actual, Iterator<? extends T> it) {
         super(it);
         this.downstream = actual;
      }

      @Override
      void fastPath() {
         Iterator<? extends T> it = this.iterator;
         ConditionalSubscriber<? super T> a = this.downstream;

         while (!this.cancelled) {
            T t;
            try {
               t = (T)it.next();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (this.cancelled) {
               return;
            }

            if (t == null) {
               a.onError(new NullPointerException("Iterator.next() returned a null value"));
               return;
            }

            a.tryOnNext(t);
            if (this.cancelled) {
               return;
            }

            boolean b;
            try {
               b = it.hasNext();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (!b) {
               if (!this.cancelled) {
                  a.onComplete();
               }

               return;
            }
         }
      }

      @Override
      void slowPath(long r) {
         long e = 0L;
         Iterator<? extends T> it = this.iterator;
         ConditionalSubscriber<? super T> a = this.downstream;

         while (true) {
            while (e == r) {
               r = this.get();
               if (e == r) {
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

            T t;
            try {
               t = (T)it.next();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (this.cancelled) {
               return;
            }

            if (t == null) {
               a.onError(new NullPointerException("Iterator.next() returned a null value"));
               return;
            }

            boolean b = a.tryOnNext(t);
            if (this.cancelled) {
               return;
            }

            boolean hasNext;
            try {
               hasNext = it.hasNext();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (!hasNext) {
               if (!this.cancelled) {
                  a.onComplete();
               }

               return;
            }

            if (b) {
               e++;
            }
         }
      }
   }

   static final class IteratorSubscription<T> extends FlowableFromIterable.BaseRangeSubscription<T> {
      private static final long serialVersionUID = -6022804456014692607L;
      final Subscriber<? super T> downstream;

      IteratorSubscription(Subscriber<? super T> actual, Iterator<? extends T> it) {
         super(it);
         this.downstream = actual;
      }

      @Override
      void fastPath() {
         Iterator<? extends T> it = this.iterator;
         Subscriber<? super T> a = this.downstream;

         while (!this.cancelled) {
            T t;
            try {
               t = (T)it.next();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (this.cancelled) {
               return;
            }

            if (t == null) {
               a.onError(new NullPointerException("Iterator.next() returned a null value"));
               return;
            }

            a.onNext(t);
            if (this.cancelled) {
               return;
            }

            boolean b;
            try {
               b = it.hasNext();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (!b) {
               if (!this.cancelled) {
                  a.onComplete();
               }

               return;
            }
         }
      }

      @Override
      void slowPath(long r) {
         long e = 0L;
         Iterator<? extends T> it = this.iterator;
         Subscriber<? super T> a = this.downstream;

         while (true) {
            while (e == r) {
               r = this.get();
               if (e == r) {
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

            T t;
            try {
               t = (T)it.next();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (this.cancelled) {
               return;
            }

            if (t == null) {
               a.onError(new NullPointerException("Iterator.next() returned a null value"));
               return;
            }

            a.onNext(t);
            if (this.cancelled) {
               return;
            }

            boolean b;
            try {
               b = it.hasNext();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               a.onError(ex);
               return;
            }

            if (!b) {
               if (!this.cancelled) {
                  a.onComplete();
               }

               return;
            }

            e++;
         }
      }
   }
}
