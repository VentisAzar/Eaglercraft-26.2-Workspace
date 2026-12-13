package com.bawnorton.mixinsquared.reflection;

import java.lang.reflect.Field;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class FieldReference<T> {
   private final Field field;

   public FieldReference(Class<?> clazz, String fieldName) {
      Field field;
      try {
         field = clazz.getDeclaredField(fieldName);
      } catch (NoSuchFieldException e) {
         throw new RuntimeException(e);
      }

      field.setAccessible(true);
      this.field = field;
   }

   public T get(Object instance) {
      try {
         return (T)this.field.get(instance);
      } catch (IllegalAccessException e) {
         throw new RuntimeException(e);
      }
   }

   public void set(Object instance, T value) {
      try {
         this.field.set(instance, value);
      } catch (IllegalAccessException e) {
         throw new RuntimeException(e);
      }
   }
}
