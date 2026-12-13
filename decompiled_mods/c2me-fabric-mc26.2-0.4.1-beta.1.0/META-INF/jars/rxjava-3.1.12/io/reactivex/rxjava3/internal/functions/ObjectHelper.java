package io.reactivex.rxjava3.internal.functions;

import io.reactivex.rxjava3.functions.BiPredicate;
import java.util.Objects;

public final class ObjectHelper {
   static final BiPredicate<Object, Object> EQUALS = new ObjectHelper.BiObjectPredicate();

   private ObjectHelper() {
      throw new IllegalStateException("No instances!");
   }

   public static <T> BiPredicate<T, T> equalsPredicate() {
      return (BiPredicate<T, T>)EQUALS;
   }

   public static int verifyPositive(int value, String paramName) {
      if (value <= 0) {
         throw new IllegalArgumentException(paramName + " > 0 required but it was " + value);
      } else {
         return value;
      }
   }

   public static long verifyPositive(long value, String paramName) {
      if (value <= 0L) {
         throw new IllegalArgumentException(paramName + " > 0 required but it was " + value);
      } else {
         return value;
      }
   }

   static final class BiObjectPredicate implements BiPredicate<Object, Object> {
      @Override
      public boolean test(Object o1, Object o2) {
         return Objects.equals(o1, o2);
      }
   }
}
