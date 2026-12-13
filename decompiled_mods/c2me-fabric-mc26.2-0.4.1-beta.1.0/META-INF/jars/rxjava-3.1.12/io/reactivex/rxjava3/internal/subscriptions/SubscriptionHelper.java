package io.reactivex.rxjava3.internal.subscriptions;

import io.reactivex.rxjava3.exceptions.ProtocolViolationException;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscription;

public enum SubscriptionHelper implements Subscription {
   CANCELLED;

   public void request(long n) {
   }

   public void cancel() {
   }

   public static boolean validate(Subscription current, Subscription next) {
      if (next == null) {
         RxJavaPlugins.onError(new NullPointerException("next is null"));
         return false;
      } else if (current != null) {
         next.cancel();
         reportSubscriptionSet();
         return false;
      } else {
         return true;
      }
   }

   public static void reportSubscriptionSet() {
      RxJavaPlugins.onError(new ProtocolViolationException("Subscription already set!"));
   }

   public static boolean validate(long n) {
      if (n <= 0L) {
         RxJavaPlugins.onError(new IllegalArgumentException("n > 0 required but it was " + n));
         return false;
      } else {
         return true;
      }
   }

   public static void reportMoreProduced(long n) {
      RxJavaPlugins.onError(new ProtocolViolationException("More produced than requested: " + n));
   }

   public static boolean set(AtomicReference<Subscription> field, Subscription s) {
      Subscription current;
      do {
         current = field.get();
         if (current == CANCELLED) {
            if (s != null) {
               s.cancel();
            }

            return false;
         }
      } while (!field.compareAndSet(current, s));

      if (current != null) {
         current.cancel();
      }

      return true;
   }

   public static boolean setOnce(AtomicReference<Subscription> field, Subscription s) {
      Objects.requireNonNull(s, "s is null");
      if (!field.compareAndSet(null, s)) {
         s.cancel();
         if (field.get() != CANCELLED) {
            reportSubscriptionSet();
         }

         return false;
      } else {
         return true;
      }
   }

   public static boolean replace(AtomicReference<Subscription> field, Subscription s) {
      Subscription current;
      do {
         current = field.get();
         if (current == CANCELLED) {
            if (s != null) {
               s.cancel();
            }

            return false;
         }
      } while (!field.compareAndSet(current, s));

      return true;
   }

   public static boolean cancel(AtomicReference<Subscription> field) {
      Subscription current = field.get();
      if (current != CANCELLED) {
         current = field.getAndSet(CANCELLED);
         if (current != CANCELLED) {
            if (current != null) {
               current.cancel();
            }

            return true;
         }
      }

      return false;
   }

   public static boolean deferredSetOnce(AtomicReference<Subscription> field, AtomicLong requested, Subscription s) {
      if (setOnce(field, s)) {
         long r = requested.getAndSet(0L);
         if (r != 0L) {
            s.request(r);
         }

         return true;
      } else {
         return false;
      }
   }

   public static void deferredRequest(AtomicReference<Subscription> field, AtomicLong requested, long n) {
      Subscription s = field.get();
      if (s != null) {
         s.request(n);
      } else if (validate(n)) {
         BackpressureHelper.add(requested, n);
         s = field.get();
         if (s != null) {
            long r = requested.getAndSet(0L);
            if (r != 0L) {
               s.request(r);
            }
         }
      }
   }

   public static boolean setOnce(AtomicReference<Subscription> field, Subscription s, long request) {
      if (setOnce(field, s)) {
         s.request(request);
         return true;
      } else {
         return false;
      }
   }
}
