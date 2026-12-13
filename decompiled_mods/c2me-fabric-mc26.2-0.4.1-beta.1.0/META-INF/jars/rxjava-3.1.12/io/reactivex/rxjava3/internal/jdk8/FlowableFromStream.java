package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.operators.QueueSubscription;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.reactivestreams.Subscriber;

public final class FlowableFromStream<T> extends Flowable<T> {
   final Stream<T> stream;

   public FlowableFromStream(Stream<T> stream) {
      this.stream = stream;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      subscribeStream(s, this.stream);
   }

   public static <T> void subscribeStream(Subscriber<? super T> s, Stream<T> stream) {
      Iterator<T> iterator;
      try {
         iterator = stream.iterator();
         if (!iterator.hasNext()) {
            EmptySubscription.complete(s);
            closeSafely(stream);
            return;
         }
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptySubscription.error(ex, s);
         closeSafely(stream);
         return;
      }

      if (s instanceof ConditionalSubscriber) {
         s.onSubscribe(new FlowableFromStream.StreamConditionalSubscription<>((ConditionalSubscriber<? super T>)s, iterator, stream));
      } else {
         s.onSubscribe(new FlowableFromStream.StreamSubscription<>(s, iterator, stream));
      }
   }

   static void closeSafely(AutoCloseable c) {
      try {
         c.close();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         RxJavaPlugins.onError(ex);
      }
   }

   abstract static class AbstractStreamSubscription<T> extends AtomicLong implements QueueSubscription<T> {
      private static final long serialVersionUID = -9082954702547571853L;
      Iterator<T> iterator;
      AutoCloseable closeable;
      volatile boolean cancelled;
      boolean once;

      AbstractStreamSubscription(Iterator<T> iterator, AutoCloseable closeable) {
         this.iterator = iterator;
         this.closeable = closeable;
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n) && BackpressureHelper.add(this, n) == 0L) {
            this.run(n);
         }
      }

      abstract void run(long n);

      public void cancel() {
         this.cancelled = true;
         this.request(1L);
      }

      @Override
      public int requestFusion(int mode) {
         if ((mode & 1) != 0) {
            this.lazySet(Long.MAX_VALUE);
            return 1;
         } else {
            return 0;
         }
      }

      @Override
      public boolean offer(@NonNull T value) {
         throw new UnsupportedOperationException();
      }

      @Override
      public boolean offer(@NonNull T v1, @NonNull T v2) {
         throw new UnsupportedOperationException();
      }

      @Nullable
      @Override
      public T poll() {
         if (this.iterator == null) {
            return null;
         }

         if (!this.once) {
            this.once = true;
         } else if (!this.iterator.hasNext()) {
            this.clear();
            return null;
         }

         return Objects.requireNonNull(this.iterator.next(), "The Stream's Iterator.next() returned a null value");
      }

      @Override
      public boolean isEmpty() {
         Iterator<T> it = this.iterator;
         if (it != null) {
            if (!this.once || it.hasNext()) {
               return false;
            }

            this.clear();
         }

         return true;
      }

      @Override
      public void clear() {
         this.iterator = null;
         AutoCloseable c = this.closeable;
         this.closeable = null;
         if (c != null) {
            FlowableFromStream.closeSafely(c);
         }
      }
   }

   static final class StreamConditionalSubscription<T> extends FlowableFromStream.AbstractStreamSubscription<T> {
      private static final long serialVersionUID = -9082954702547571853L;
      final ConditionalSubscriber<? super T> downstream;

      StreamConditionalSubscription(ConditionalSubscriber<? super T> downstream, Iterator<T> iterator, AutoCloseable closeable) {
         super(iterator, closeable);
         this.downstream = downstream;
      }

      @Override
      public void run(long n) {
         long emitted = 0L;
         Iterator<T> iterator = this.iterator;
         ConditionalSubscriber<? super T> downstream = this.downstream;

         while (true) {
            if (this.cancelled) {
               this.clear();
               break;
            }

            T next;
            try {
               next = Objects.requireNonNull(iterator.next(), "The Stream's Iterator returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               downstream.onError(ex);
               this.cancelled = true;
               continue;
            }

            if (downstream.tryOnNext(next)) {
               emitted++;
            }

            if (!this.cancelled) {
               try {
                  if (!iterator.hasNext()) {
                     downstream.onComplete();
                     this.cancelled = true;
                     continue;
                  }
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  downstream.onError(ex);
                  this.cancelled = true;
                  continue;
               }

               if (emitted == n) {
                  n = this.get();
                  if (emitted == n) {
                     if (this.compareAndSet(n, 0L)) {
                        break;
                     }

                     n = this.get();
                  }
               }
            }
         }
      }
   }

   static final class StreamSubscription<T> extends FlowableFromStream.AbstractStreamSubscription<T> {
      private static final long serialVersionUID = -9082954702547571853L;
      final Subscriber<? super T> downstream;

      StreamSubscription(Subscriber<? super T> downstream, Iterator<T> iterator, AutoCloseable closeable) {
         super(iterator, closeable);
         this.downstream = downstream;
      }

      @Override
      public void run(long n) {
         long emitted = 0L;
         Iterator<T> iterator = this.iterator;
         Subscriber<? super T> downstream = this.downstream;

         while (true) {
            if (this.cancelled) {
               this.clear();
               break;
            }

            T next;
            try {
               next = Objects.requireNonNull(iterator.next(), "The Stream's Iterator returned a null value");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               downstream.onError(ex);
               this.cancelled = true;
               continue;
            }

            downstream.onNext(next);
            if (!this.cancelled) {
               try {
                  if (!iterator.hasNext()) {
                     downstream.onComplete();
                     this.cancelled = true;
                     continue;
                  }
               } catch (Throwable ex) {
                  Exceptions.throwIfFatal(ex);
                  downstream.onError(ex);
                  this.cancelled = true;
                  continue;
               }

               if (++emitted == n) {
                  n = this.get();
                  if (emitted == n) {
                     if (this.compareAndSet(n, 0L)) {
                        break;
                     }

                     n = this.get();
                  }
               }
            }
         }
      }
   }
}
