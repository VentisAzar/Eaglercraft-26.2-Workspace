package com.seibel.distanthorizons.core.util;

import java.util.HashMap;
import java.util.Map;

public class NumberUtil {
   public static Map<Class<?>, Number> minValues = new HashMap<Class<?>, Number>() {
      {
         this.put(Byte.class, -128);
         this.put(Short.class, -32768);
         this.put(Integer.class, Integer.MIN_VALUE);
         this.put(Long.class, Long.MIN_VALUE);
         this.put(Double.class, Double.MIN_VALUE);
         this.put(Float.class, Float.MIN_VALUE);
      }
   };
   public static Map<Class<?>, Number> maxValues = new HashMap<Class<?>, Number>() {
      {
         this.put(Byte.class, 127);
         this.put(Short.class, 32767);
         this.put(Integer.class, Integer.MAX_VALUE);
         this.put(Long.class, Long.MAX_VALUE);
         this.put(Double.class, Double.MAX_VALUE);
         this.put(Float.class, Float.MAX_VALUE);
      }
   };

   public static Number getMinimum(Class<?> c) {
      return minValues.get(c);
   }

   public static Number getMaximum(Class<?> c) {
      return maxValues.get(c);
   }

   public static boolean greaterThan(Number a, Number b) {
      if (a.getClass() != b.getClass()) {
         return false;
      } else {
         Class<?> typeClass = a.getClass();
         if (typeClass == Byte.class) {
            return a.byteValue() > b.byteValue();
         } else if (typeClass == Short.class) {
            return a.shortValue() > b.shortValue();
         } else if (typeClass == Integer.class) {
            return a.intValue() > b.intValue();
         } else if (typeClass == Long.class) {
            return a.longValue() > b.longValue();
         } else if (typeClass == Double.class) {
            return a.doubleValue() > b.doubleValue();
         } else {
            return typeClass == Float.class ? a.floatValue() > b.floatValue() : false;
         }
      }
   }

   public static boolean lessThan(Number a, Number b) {
      if (a.getClass() != b.getClass()) {
         return false;
      } else {
         Class<?> typeClass = a.getClass();
         if (typeClass == Byte.class) {
            return a.byteValue() < b.byteValue();
         } else if (typeClass == Short.class) {
            return a.shortValue() < b.shortValue();
         } else if (typeClass == Integer.class) {
            return a.intValue() < b.intValue();
         } else if (typeClass == Long.class) {
            return a.longValue() < b.longValue();
         } else if (typeClass == Double.class) {
            return a.doubleValue() < b.doubleValue();
         } else {
            return typeClass == Float.class ? a.floatValue() < b.floatValue() : false;
         }
      }
   }
}
