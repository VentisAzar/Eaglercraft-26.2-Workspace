package DistantHorizons.libraries.tukaani.xz;

import java.lang.ref.Reference;
import java.lang.ref.SoftReference;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map.Entry;

public class BasicArrayCache extends ArrayCache {
   private static final int CACHEABLE_SIZE_MIN = 32768;
   private static final int STACKS_MAX = 32;
   private static final int ELEMENTS_PER_STACK = 512;
   private final BasicArrayCache.CacheMap<byte[]> byteArrayCache = new BasicArrayCache.CacheMap<>();
   private final BasicArrayCache.CacheMap<int[]> intArrayCache = new BasicArrayCache.CacheMap<>();

   public static BasicArrayCache getInstance() {
      return BasicArrayCache.LazyHolder.INSTANCE;
   }

   private static <T> T getArray(BasicArrayCache.CacheMap<T> cache, int size) {
      if (size < 32768) {
         return null;
      }

      BasicArrayCache.CyclicStack<Reference<T>> stack;
      synchronized (cache) {
         stack = cache.get(size);
      }

      if (stack == null) {
         return null;
      }

      T array;
      do {
         Reference<T> r = stack.pop();
         if (r == null) {
            return null;
         }

         array = r.get();
      } while (array == null);

      return array;
   }

   private static <T> void putArray(BasicArrayCache.CacheMap<T> cache, T array, int size) {
      if (size >= 32768) {
         BasicArrayCache.CyclicStack<Reference<T>> stack;
         synchronized (cache) {
            stack = cache.get(size);
            if (stack == null) {
               stack = new BasicArrayCache.CyclicStack<>();
               cache.put(size, stack);
            }
         }

         stack.push(new SoftReference<>(array));
      }
   }

   @Override
   public byte[] getByteArray(int size, boolean fillWithZeros) {
      byte[] array = getArray(this.byteArrayCache, size);
      if (array == null) {
         array = new byte[size];
      } else if (fillWithZeros) {
         Arrays.fill(array, (byte)0);
      }

      return array;
   }

   @Override
   public void putArray(byte[] array) {
      putArray(this.byteArrayCache, array, array.length);
   }

   @Override
   public int[] getIntArray(int size, boolean fillWithZeros) {
      int[] array = getArray(this.intArrayCache, size);
      if (array == null) {
         array = new int[size];
      } else if (fillWithZeros) {
         Arrays.fill(array, 0);
      }

      return array;
   }

   @Override
   public void putArray(int[] array) {
      putArray(this.intArrayCache, array, array.length);
   }

   private static class CacheMap<T> extends LinkedHashMap<Integer, BasicArrayCache.CyclicStack<Reference<T>>> {
      private static final long serialVersionUID = 1L;

      public CacheMap() {
         super(64, 0.75F, true);
      }

      @Override
      protected boolean removeEldestEntry(Entry<Integer, BasicArrayCache.CyclicStack<Reference<T>>> eldest) {
         return this.size() > 32;
      }
   }

   private static class CyclicStack<T> {
      private final T[] elements = (T[])(new Object[512]);
      private int pos = 0;

      private CyclicStack() {
      }

      public synchronized T pop() {
         T e = this.elements[this.pos];
         this.elements[this.pos] = null;
         this.pos = this.pos - 1 & 511;
         return e;
      }

      public synchronized void push(T e) {
         this.pos = this.pos + 1 & 511;
         this.elements[this.pos] = e;
      }
   }

   private static final class LazyHolder {
      static final BasicArrayCache INSTANCE = new BasicArrayCache();
   }
}
