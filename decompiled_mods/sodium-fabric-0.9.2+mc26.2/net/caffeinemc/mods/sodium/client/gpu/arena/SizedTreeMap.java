package net.caffeinemc.mods.sodium.client.gpu.arena;

import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Map.Entry;

public class SizedTreeMap<V extends SizedTreeMap.Sized> extends TreeMap<Long, V> {
   private Entry<Long, V> cachedHighestEntry = null;

   public SizedTreeMap() {
      super(Long::compareUnsigned);
   }

   public V addSized(V value) {
      long key = value.makeKey();
      V previous = super.put(key, value);
      if (this.cachedHighestEntry != null && Long.compareUnsigned(key, this.cachedHighestEntry.getKey()) > 0) {
         this.cachedHighestEntry = null;
      }

      return previous;
   }

   public V removeSized(V value) {
      V removed = super.remove(value.makeKey());
      this.clearCacheWithRemoved(removed);
      return removed;
   }

   private void clearCacheWithRemoved(V removed) {
      if (this.cachedHighestEntry != null && this.cachedHighestEntry.getValue() == removed) {
         this.cachedHighestEntry = null;
      }
   }

   public V removeFirstOfSizeAtLeast(long requiredSize) {
      SortedMap<Long, V> tailMap = this.tailMap(requiredSize << 32);
      if (tailMap.isEmpty()) {
         return null;
      }

      V removed = tailMap.pollFirstEntry().getValue();
      this.clearCacheWithRemoved(removed);
      return removed;
   }

   public V removeNext() {
      Entry<Long, V> entry = this.pollFirstEntry();
      if (entry == null) {
         return null;
      }

      V removed = entry.getValue();
      this.clearCacheWithRemoved(removed);
      return removed;
   }

   public Entry<Long, V> getLargestEntry() {
      if (this.cachedHighestEntry == null && !this.isEmpty()) {
         this.cachedHighestEntry = this.lastEntry();
      }

      return this.cachedHighestEntry;
   }

   public long getLargestSize() {
      Entry<Long, V> entry = this.getLargestEntry();
      return entry != null ? entry.getKey() >>> 32 : 0L;
   }

   interface Sized {
      long getSize();

      long getIdentifier();

      default long makeKey() {
         return this.getSize() << 32 | this.getIdentifier() & 4294967295L;
      }
   }
}
