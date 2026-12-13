package net.caffeinemc.mods.sodium.client.render.chunk.compile.estimation;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.AbstractMap.SimpleEntry;
import java.util.Map.Entry;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class UploadDurationEstimator extends ExpDecayLinear2DEstimator<Void> {
   public static final double NEW_DATA_RATIO = 0.05;
   public static final int INITIAL_SAMPLE_TARGET = 100;
   public static final int MIN_BATCH_SIZE = 100;
   private static final long INITIAL_UPLOAD_TIME_ESTIMATE = 100000L;

   public UploadDurationEstimator() {
      super(0.05, 100, 100, 100000L);
   }

   public long estimateUploadDuration(long size) {
      return this.predict(null, size);
   }

   @Override
   protected <T> Map<Void, T> createMap() {
      return new UploadDurationEstimator.VoidKeyMap<>();
   }

   private static class VoidKeyMap<T> implements Map<Void, T> {
      private T value;

      @Override
      public int size() {
         return this.value == null ? 0 : 1;
      }

      @Override
      public boolean isEmpty() {
         return this.value == null;
      }

      @Override
      public boolean containsKey(Object o) {
         return o == null;
      }

      @Override
      public boolean containsValue(Object o) {
         return this.value != null && this.value.equals(o);
      }

      @Override
      public T get(Object o) {
         return o == null ? this.value : null;
      }

      public @Nullable T put(Void unused, T t) {
         T oldValue = this.value;
         this.value = t;
         return oldValue;
      }

      @Override
      public T remove(Object o) {
         if (o == null) {
            T oldValue = this.value;
            this.value = null;
            return oldValue;
         } else {
            return null;
         }
      }

      @Override
      public void putAll(@NonNull Map<? extends Void, ? extends T> map) {
         if (map.containsKey(null)) {
            this.value = (T)map.get(null);
         }
      }

      @Override
      public void clear() {
         this.value = null;
      }

      @Override
      public @NonNull Set<Void> keySet() {
         return this.value != null ? Collections.singleton(null) : Set.of();
      }

      @Override
      public @NonNull Collection<T> values() {
         return this.value != null ? Collections.singleton(this.value) : Collections.emptyList();
      }

      @Override
      public @NonNull Set<Entry<Void, T>> entrySet() {
         return this.value != null ? Collections.singleton(new SimpleEntry<>(null, this.value)) : Collections.emptySet();
      }
   }
}
