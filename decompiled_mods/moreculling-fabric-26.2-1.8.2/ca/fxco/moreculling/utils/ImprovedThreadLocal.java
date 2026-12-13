package ca.fxco.moreculling.utils;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public class ImprovedThreadLocal<T> extends ThreadLocal<T> {
   private static final Map<Thread, Map<ThreadLocal<?>, Object>> STRONG_REFERENCES_TO_TL_VALUES = Collections.synchronizedMap(new WeakHashMap<>());
   private static final ThreadLocal<WeakReference<Map<ThreadLocal<?>, Object>>> WR_THREAD_LOCALS = new ThreadLocal<WeakReference<Map<ThreadLocal<?>, Object>>>() {
      protected WeakReference<Map<ThreadLocal<?>, Object>> initialValue() {
         Map<ThreadLocal<?>, Object> value = new WeakHashMap<>();
         ImprovedThreadLocal.STRONG_REFERENCES_TO_TL_VALUES.put(Thread.currentThread(), value);
         return new WeakReference<>(value);
      }
   };

   @Override
   public T get() {
      Map<ThreadLocal<?>, Object> threadLocalMap = WR_THREAD_LOCALS.get().get();
      T value;
      if (threadLocalMap == null || (value = (T)threadLocalMap.get(this)) == null && !threadLocalMap.containsKey(this)) {
         value = this.initialValue();
         this.set(value);
      }

      return value;
   }

   @Override
   public void set(T value) {
      WR_THREAD_LOCALS.get().get().put(this, value);
   }

   @Override
   public void remove() {
      WR_THREAD_LOCALS.get().get().remove(this);
   }
}
