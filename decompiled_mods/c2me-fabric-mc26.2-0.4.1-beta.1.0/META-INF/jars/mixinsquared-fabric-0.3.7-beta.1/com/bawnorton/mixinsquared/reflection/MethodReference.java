package com.bawnorton.mixinsquared.reflection;

import java.lang.reflect.Method;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class MethodReference<T> {
   private final Method method;

   public MethodReference(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
      Method method;
      try {
         method = clazz.getDeclaredMethod(methodName, parameterTypes);
      } catch (NoSuchMethodException e) {
         throw new RuntimeException(e);
      }

      method.setAccessible(true);
      this.method = method;
   }

   public T invoke(Object instance, Object... args) {
      try {
         return (T)this.method.invoke(instance, args);
      } catch (ReflectiveOperationException e) {
         throw new RuntimeException(e);
      }
   }
}
