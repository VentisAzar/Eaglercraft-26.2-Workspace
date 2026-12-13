package com.ishland.c2me.base.common.structs;

import it.unimi.dsi.fastutil.longs.LongCollection;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;

public class LongHashSet implements LongSet {
   private final HashSet<Long> delegate = new HashSet<>();

   public int size() {
      return this.delegate.size();
   }

   public boolean isEmpty() {
      return this.delegate.isEmpty();
   }

   @NotNull
   public LongIterator iterator() {
      final Iterator<Long> iterator = this.delegate.iterator();
      return new LongIterator() {
         public long nextLong() {
            return iterator.next();
         }

         public boolean hasNext() {
            return iterator.hasNext();
         }

         public void remove() {
            iterator.remove();
         }
      };
   }

   @NotNull
   public Object[] toArray() {
      return this.delegate.toArray();
   }

   @NotNull
   public <T> T[] toArray(@NotNull T[] a) {
      return (T[])this.delegate.toArray(a);
   }

   public boolean containsAll(@NotNull Collection<?> c) {
      return this.delegate.containsAll(c);
   }

   public boolean addAll(@NotNull Collection<? extends Long> c) {
      return this.delegate.addAll(c);
   }

   public boolean removeAll(@NotNull Collection<?> c) {
      return this.delegate.removeAll(c);
   }

   public boolean retainAll(@NotNull Collection<?> c) {
      return this.delegate.retainAll(c);
   }

   public void clear() {
      this.delegate.clear();
   }

   public boolean add(long key) {
      return this.delegate.add(key);
   }

   public boolean contains(long key) {
      return this.delegate.contains(key);
   }

   public long[] toLongArray() {
      return this.delegate.stream().mapToLong(value -> value).toArray();
   }

   public long[] toLongArray(long[] a) {
      long[] longs = this.toLongArray();

      for (int i = 0; i < longs.length && i < a.length; i++) {
         a[i] = longs[i];
      }

      return a;
   }

   public long[] toArray(long[] a) {
      return this.toLongArray(a);
   }

   public boolean addAll(LongCollection c) {
      return this.delegate.addAll(c);
   }

   public boolean containsAll(LongCollection c) {
      return this.delegate.containsAll(c);
   }

   public boolean removeAll(LongCollection c) {
      return this.delegate.removeAll(c);
   }

   public boolean retainAll(LongCollection c) {
      return this.delegate.retainAll(c);
   }

   public boolean remove(long k) {
      return this.delegate.remove(k);
   }
}
