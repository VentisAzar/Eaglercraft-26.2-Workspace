package com.mr_toad.lib.mtjava.collections;

import java.util.Arrays;
import java.util.Collection;

public class UniqueRandomizedList<T> extends RandomizedList<T> {
   public UniqueRandomizedList(int initialCapacity) {
      super(initialCapacity);
   }

   public UniqueRandomizedList() {
   }

   @SafeVarargs
   public UniqueRandomizedList(T... elements) {
      super(Arrays.asList(elements));
   }

   public UniqueRandomizedList(Collection<? extends T> c) {
      super(c);
   }

   @Override
   public boolean add(T e) {
      return !this.contains(e) ? super.add(e) : false;
   }

   @Override
   public boolean addAll(Collection<? extends T> c) {
      boolean added = false;

      for (T e : c) {
         if (this.add(e)) {
            added = true;
         }
      }

      return added;
   }
}
