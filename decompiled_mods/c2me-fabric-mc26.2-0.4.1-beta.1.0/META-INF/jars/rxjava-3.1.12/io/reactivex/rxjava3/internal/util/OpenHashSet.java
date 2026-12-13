package io.reactivex.rxjava3.internal.util;

public final class OpenHashSet<T> {
   private static final int INT_PHI = -1640531527;
   final float loadFactor;
   int mask;
   int size;
   int maxSize;
   T[] keys;

   public OpenHashSet() {
      this(16, 0.75F);
   }

   public OpenHashSet(int capacity) {
      this(capacity, 0.75F);
   }

   public OpenHashSet(int capacity, float loadFactor) {
      this.loadFactor = loadFactor;
      int c = Pow2.roundToPowerOfTwo(capacity);
      this.mask = c - 1;
      this.maxSize = (int)(loadFactor * c);
      this.keys = (T[])(new Object[c]);
   }

   public boolean add(T value) {
      T[] a = this.keys;
      int m = this.mask;
      int pos = mix(value.hashCode()) & m;
      T curr = a[pos];
      if (curr != null) {
         if (curr.equals(value)) {
            return false;
         }

         while (true) {
            pos = pos + 1 & m;
            curr = a[pos];
            if (curr == null) {
               break;
            }

            if (curr.equals(value)) {
               return false;
            }
         }
      }

      a[pos] = value;
      if (++this.size >= this.maxSize) {
         this.rehash();
      }

      return true;
   }

   public boolean remove(T value) {
      T[] a = this.keys;
      int m = this.mask;
      int pos = mix(value.hashCode()) & m;
      T curr = a[pos];
      if (curr == null) {
         return false;
      }

      if (curr.equals(value)) {
         return this.removeEntry(pos, a, m);
      }

      do {
         pos = pos + 1 & m;
         curr = a[pos];
         if (curr == null) {
            return false;
         }
      } while (!curr.equals(value));

      return this.removeEntry(pos, a, m);
   }

   boolean removeEntry(int pos, T[] a, int m) {
      this.size--;

      while (true) {
         int last = pos;
         pos = pos + 1 & m;

         while (true) {
            T curr = a[pos];
            if (curr == null) {
               a[last] = null;
               return true;
            }

            int slot = mix(curr.hashCode()) & m;
            if (last <= pos ? last >= slot || slot > pos : last >= slot && slot > pos) {
               a[last] = curr;
               break;
            }

            pos = pos + 1 & m;
         }
      }
   }

   void rehash() {
      T[] a = this.keys;
      int i = a.length;
      int newCap = i << 1;
      int m = newCap - 1;
      T[] b = (T[])(new Object[newCap]);
      int j = this.size;

      while (j-- != 0) {
         while (a[--i] == null) {
         }

         int pos = mix(a[i].hashCode()) & m;
         if (b[pos] != null) {
            do {
               pos = pos + 1 & m;
            } while (b[pos] != null);
         }

         b[pos] = a[i];
      }

      this.mask = m;
      this.maxSize = (int)(newCap * this.loadFactor);
      this.keys = b;
   }

   static int mix(int x) {
      int h = x * -1640531527;
      return h ^ h >>> 16;
   }

   public Object[] keys() {
      return this.keys;
   }

   public int size() {
      return this.size;
   }
}
