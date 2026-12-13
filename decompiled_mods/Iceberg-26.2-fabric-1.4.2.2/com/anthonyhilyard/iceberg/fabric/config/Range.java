package com.anthonyhilyard.iceberg.fabric.config;

import com.anthonyhilyard.iceberg.Iceberg;
import java.util.function.Predicate;

class Range<V> implements Predicate<Object> {
   private final Class<? extends V> clazz;
   private final V min;
   private final V max;

   Range(Class<V> clazz, V min, V max) {
      this.clazz = clazz;
      this.min = min;
      this.max = max;
   }

   public Class<? extends V> getClazz() {
      return this.clazz;
   }

   public V getMin() {
      return this.min;
   }

   public V getMax() {
      return this.max;
   }

   private boolean isNumber(Object other) {
      return Number.class.isAssignableFrom(this.clazz) && other instanceof Number;
   }

   @Override
   public boolean test(Object t) {
      if (this.isNumber(t)) {
         Number n = (Number)t;
         boolean result = ((Number)this.min).doubleValue() <= n.doubleValue() && n.doubleValue() <= ((Number)this.max).doubleValue();
         if (!result) {
            Iceberg.LOGGER
               .debug("Range value {} is not within its bounds {}-{}", n.doubleValue(), ((Number)this.min).doubleValue(), ((Number)this.max).doubleValue());
         }

         return result;
      } else if (!this.clazz.isInstance(t)) {
         return false;
      } else if (!(t instanceof Comparable c)) {
         return false;
      } else {
         boolean result = c.compareTo(this.min) >= 0 && c.compareTo(this.max) <= 0;
         if (!result) {
            Iceberg.LOGGER.debug("Range value {} is not within its bounds {}-{}", c, this.min, this.max);
         }

         return result;
      }
   }

   public V correct(V value, V defaultValue) {
      if (this.isNumber(value)) {
         Number n = (Number)value;
         return n.doubleValue() < ((Number)this.min).doubleValue() ? this.min : (n.doubleValue() > ((Number)this.max).doubleValue() ? this.max : value);
      } else if (!this.clazz.isInstance(value)) {
         return defaultValue;
      } else if (value instanceof Comparable c) {
         return c.compareTo(this.min) < 0 ? this.min : (c.compareTo(this.max) > 0 ? this.max : value);
      } else {
         return defaultValue;
      }
   }

   @Override
   public String toString() {
      if (this.clazz == Integer.class) {
         if (this.max.equals(Integer.MAX_VALUE)) {
            return "> " + this.min;
         }

         if (this.min.equals(Integer.MIN_VALUE)) {
            return "< " + this.max;
         }
      }

      return this.min + " ~ " + this.max;
   }
}
