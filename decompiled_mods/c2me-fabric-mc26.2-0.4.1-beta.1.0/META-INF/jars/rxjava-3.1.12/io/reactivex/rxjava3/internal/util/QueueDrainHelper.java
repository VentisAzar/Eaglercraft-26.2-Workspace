package io.reactivex.rxjava3.internal.util;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.BooleanSupplier;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscArrayQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicLong;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class QueueDrainHelper {
   static final long COMPLETED_MASK = Long.MIN_VALUE;
   static final long REQUESTED_MASK = Long.MAX_VALUE;

   private QueueDrainHelper() {
      throw new IllegalStateException("No instances!");
   }

   public static <T, U> void drainMaxLoop(SimplePlainQueue<T> q, Subscriber<? super U> a, boolean delayError, Disposable dispose, QueueDrain<T, U> qd) {
      int missed = 1;

      while (true) {
         boolean d = qd.done();
         T v = q.poll();
         boolean empty = v == null;
         if (checkTerminated(d, empty, a, delayError, q, qd)) {
            if (dispose != null) {
               dispose.dispose();
            }

            return;
         }

         if (empty) {
            missed = qd.leave(-missed);
            if (missed == 0) {
               return;
            }
         } else {
            long r = qd.requested();
            if (r == 0L) {
               q.clear();
               if (dispose != null) {
                  dispose.dispose();
               }

               a.onError(MissingBackpressureException.createDefault());
               return;
            }

            if (qd.accept(a, v) && r != Long.MAX_VALUE) {
               qd.produced(1L);
            }
         }
      }
   }

   public static <T, U> boolean checkTerminated(boolean d, boolean empty, Subscriber<?> s, boolean delayError, SimpleQueue<?> q, QueueDrain<T, U> qd) {
      if (qd.cancelled()) {
         q.clear();
         return true;
      }

      if (d) {
         if (delayError) {
            if (empty) {
               Throwable err = qd.error();
               if (err != null) {
                  s.onError(err);
               } else {
                  s.onComplete();
               }

               return true;
            }
         } else {
            Throwable err = qd.error();
            if (err != null) {
               q.clear();
               s.onError(err);
               return true;
            }

            if (empty) {
               s.onComplete();
               return true;
            }
         }
      }

      return false;
   }

   public static <T, U> void drainLoop(SimplePlainQueue<T> q, Observer<? super U> a, boolean delayError, Disposable dispose, ObservableQueueDrain<T, U> qd) {
      int missed = 1;

      while (!checkTerminated(qd.done(), q.isEmpty(), a, delayError, q, dispose, qd)) {
         while (true) {
            boolean d = qd.done();
            T v = q.poll();
            boolean empty = v == null;
            if (checkTerminated(d, empty, a, delayError, q, dispose, qd)) {
               return;
            }

            if (empty) {
               missed = qd.leave(-missed);
               if (missed == 0) {
                  return;
               }
               break;
            }

            qd.accept(a, v);
         }
      }
   }

   public static <T, U> boolean checkTerminated(
      boolean d, boolean empty, Observer<?> observer, boolean delayError, SimpleQueue<?> q, Disposable disposable, ObservableQueueDrain<T, U> qd
   ) {
      if (qd.cancelled()) {
         q.clear();
         disposable.dispose();
         return true;
      }

      if (d) {
         if (delayError) {
            if (empty) {
               if (disposable != null) {
                  disposable.dispose();
               }

               Throwable err = qd.error();
               if (err != null) {
                  observer.onError(err);
               } else {
                  observer.onComplete();
               }

               return true;
            }
         } else {
            Throwable err = qd.error();
            if (err != null) {
               q.clear();
               if (disposable != null) {
                  disposable.dispose();
               }

               observer.onError(err);
               return true;
            }

            if (empty) {
               if (disposable != null) {
                  disposable.dispose();
               }

               observer.onComplete();
               return true;
            }
         }
      }

      return false;
   }

   public static <T> SimpleQueue<T> createQueue(int capacityHint) {
      return capacityHint < 0 ? new SpscLinkedArrayQueue<>(-capacityHint) : new SpscArrayQueue<>(capacityHint);
   }

   public static void request(Subscription s, int prefetch) {
      s.request(prefetch < 0 ? Long.MAX_VALUE : prefetch);
   }

   public static <T> boolean postCompleteRequest(long n, Subscriber<? super T> actual, Queue<T> queue, AtomicLong state, BooleanSupplier isCancelled) {
      long r;
      long u;
      do {
         r = state.get();
         long r0 = r & Long.MAX_VALUE;
         u = r & Long.MIN_VALUE | BackpressureHelper.addCap(r0, n);
      } while (!state.compareAndSet(r, u));

      if (r == Long.MIN_VALUE) {
         postCompleteDrain(n | Long.MIN_VALUE, actual, queue, state, isCancelled);
         return true;
      } else {
         return false;
      }
   }

   static boolean isCancelled(BooleanSupplier cancelled) {
      try {
         return cancelled.getAsBoolean();
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         return true;
      }
   }

   static <T> boolean postCompleteDrain(long n, Subscriber<? super T> actual, Queue<T> queue, AtomicLong state, BooleanSupplier isCancelled) {
      long e = n & Long.MIN_VALUE;

      while (true) {
         while (e == n) {
            if (isCancelled(isCancelled)) {
               return true;
            }

            if (queue.isEmpty()) {
               actual.onComplete();
               return true;
            }

            n = state.get();
            if (n == e) {
               n = state.addAndGet(-(e & Long.MAX_VALUE));
               if ((n & Long.MAX_VALUE) == 0L) {
                  return false;
               }

               e = n & Long.MIN_VALUE;
            }
         }

         if (isCancelled(isCancelled)) {
            return true;
         }

         T t = queue.poll();
         if (t == null) {
            actual.onComplete();
            return true;
         }

         actual.onNext(t);
         e++;
      }
   }

   public static <T> void postComplete(Subscriber<? super T> actual, Queue<T> queue, AtomicLong state, BooleanSupplier isCancelled) {
      if (queue.isEmpty()) {
         actual.onComplete();
      } else if (!postCompleteDrain(state.get(), actual, queue, state, isCancelled)) {
         long r;
         long u;
         do {
            r = state.get();
            if ((r & Long.MIN_VALUE) != 0L) {
               return;
            }

            u = r | Long.MIN_VALUE;
         } while (!state.compareAndSet(r, u));

         if (r != 0L) {
            postCompleteDrain(u, actual, queue, state, isCancelled);
         }
      }
   }
}
