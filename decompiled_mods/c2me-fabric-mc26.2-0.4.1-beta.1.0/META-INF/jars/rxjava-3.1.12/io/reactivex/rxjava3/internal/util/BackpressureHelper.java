package io.reactivex.rxjava3.internal.util;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicLong;

public final class BackpressureHelper {
   private BackpressureHelper() {
      throw new IllegalStateException("No instances!");
   }

   public static long addCap(long a, long b) {
      long u = a + b;
      return u < 0L ? Long.MAX_VALUE : u;
   }

   public static long multiplyCap(long a, long b) {
      long u = a * b;
      return (a | b) >>> 31 != 0L && u / a != b ? Long.MAX_VALUE : u;
   }

   public static long add(@NonNull AtomicLong requested, long n) {
      long r;
      long u;
      do {
         r = requested.get();
         if (r == Long.MAX_VALUE) {
            return Long.MAX_VALUE;
         }

         u = addCap(r, n);
      } while (!requested.compareAndSet(r, u));

      return r;
   }

   public static long addCancel(@NonNull AtomicLong requested, long n) {
      long r;
      long u;
      do {
         r = requested.get();
         if (r == Long.MIN_VALUE) {
            return Long.MIN_VALUE;
         }

         if (r == Long.MAX_VALUE) {
            return Long.MAX_VALUE;
         }

         u = addCap(r, n);
      } while (!requested.compareAndSet(r, u));

      return r;
   }

   public static long produced(@NonNull AtomicLong requested, long n) {
      long current;
      long update;
      do {
         current = requested.get();
         if (current == Long.MAX_VALUE) {
            return Long.MAX_VALUE;
         }

         update = current - n;
         if (update < 0L) {
            RxJavaPlugins.onError(new IllegalStateException("More produced than requested: " + update));
            update = 0L;
         }
      } while (!requested.compareAndSet(current, update));

      return update;
   }

   public static long producedCancel(@NonNull AtomicLong requested, long n) {
      long current;
      long update;
      do {
         current = requested.get();
         if (current == Long.MIN_VALUE) {
            return Long.MIN_VALUE;
         }

         if (current == Long.MAX_VALUE) {
            return Long.MAX_VALUE;
         }

         update = current - n;
         if (update < 0L) {
            RxJavaPlugins.onError(new IllegalStateException("More produced than requested: " + update));
            update = 0L;
         }
      } while (!requested.compareAndSet(current, update));

      return update;
   }
}
