package me.fzzyhmstrs.particle_core;

import java.io.Serializable;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Spliterator;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Stream;
import org.jetbrains.annotations.NotNull;

public class SynchronizedIdentityHashMap<K, V> extends IdentityHashMap<K, V> {
   private final IdentityHashMap<K, V> m;
   final Object mutex;
   private transient Set<K> keySet;
   private transient Set<Entry<K, V>> entrySet;
   private transient Collection<V> values;

   public SynchronizedIdentityHashMap(IdentityHashMap<K, V> m) {
      this.m = Objects.requireNonNull(m);
      this.mutex = this;
   }

   @Override
   public int size() {
      synchronized (this.mutex) {
         return this.m.size();
      }
   }

   @Override
   public boolean isEmpty() {
      synchronized (this.mutex) {
         return this.m.isEmpty();
      }
   }

   @Override
   public boolean containsKey(Object key) {
      synchronized (this.mutex) {
         return this.m.containsKey(key);
      }
   }

   @Override
   public boolean containsValue(Object value) {
      synchronized (this.mutex) {
         return this.m.containsValue(value);
      }
   }

   @Override
   public V get(Object key) {
      synchronized (this.mutex) {
         return this.m.get(key);
      }
   }

   @Override
   public V put(K key, V value) {
      synchronized (this.mutex) {
         return this.m.put(key, value);
      }
   }

   @Override
   public V remove(Object key) {
      synchronized (this.mutex) {
         return this.m.remove(key);
      }
   }

   @Override
   public void putAll(@NotNull Map<? extends K, ? extends V> map) {
      synchronized (this.mutex) {
         this.m.putAll(map);
      }
   }

   @Override
   public void clear() {
      synchronized (this.mutex) {
         this.m.clear();
      }
   }

   @NotNull
   @Override
   public Set<K> keySet() {
      synchronized (this.mutex) {
         if (this.keySet == null) {
            this.keySet = new SynchronizedIdentityHashMap.SynchronizedSet<>(this.m.keySet(), this.mutex);
         }

         return this.keySet;
      }
   }

   @NotNull
   @Override
   public Set<Entry<K, V>> entrySet() {
      synchronized (this.mutex) {
         if (this.entrySet == null) {
            this.entrySet = new SynchronizedIdentityHashMap.SynchronizedSet<>(this.m.entrySet(), this.mutex);
         }

         return this.entrySet;
      }
   }

   @NotNull
   @Override
   public Collection<V> values() {
      synchronized (this.mutex) {
         if (this.values == null) {
            this.values = new SynchronizedIdentityHashMap.SynchronizedCollection<>(this.m.values(), this.mutex);
         }

         return this.values;
      }
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      }

      synchronized (this.mutex) {
         return this.m.equals(o);
      }
   }

   @Override
   public int hashCode() {
      synchronized (this.mutex) {
         return this.m.hashCode();
      }
   }

   @Override
   public String toString() {
      synchronized (this.mutex) {
         return this.m.toString();
      }
   }

   @Override
   public V getOrDefault(Object k, V defaultValue) {
      synchronized (this.mutex) {
         return this.m.getOrDefault(k, defaultValue);
      }
   }

   @Override
   public void forEach(BiConsumer<? super K, ? super V> action) {
      synchronized (this.mutex) {
         this.m.forEach(action);
      }
   }

   @Override
   public void replaceAll(BiFunction<? super K, ? super V, ? extends V> function) {
      synchronized (this.mutex) {
         this.m.replaceAll(function);
      }
   }

   @Override
   public V putIfAbsent(K key, V value) {
      synchronized (this.mutex) {
         return this.m.putIfAbsent(key, value);
      }
   }

   @Override
   public boolean remove(Object key, Object value) {
      synchronized (this.mutex) {
         return this.m.remove(key, value);
      }
   }

   @Override
   public boolean replace(K key, V oldValue, V newValue) {
      synchronized (this.mutex) {
         return this.m.replace(key, oldValue, newValue);
      }
   }

   @Override
   public V replace(K key, V value) {
      synchronized (this.mutex) {
         return this.m.replace(key, value);
      }
   }

   @Override
   public V computeIfAbsent(K key, @NotNull Function<? super K, ? extends V> mappingFunction) {
      synchronized (this.mutex) {
         return this.m.computeIfAbsent(key, mappingFunction);
      }
   }

   @Override
   public V computeIfPresent(K key, @NotNull BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
      synchronized (this.mutex) {
         return this.m.computeIfPresent(key, remappingFunction);
      }
   }

   @Override
   public V compute(K key, @NotNull BiFunction<? super K, ? super V, ? extends V> remappingFunction) {
      synchronized (this.mutex) {
         return this.m.compute(key, remappingFunction);
      }
   }

   @Override
   public V merge(K key, @NotNull V value, @NotNull BiFunction<? super V, ? super V, ? extends V> remappingFunction) {
      synchronized (this.mutex) {
         return this.m.merge(key, value, remappingFunction);
      }
   }

   static class SynchronizedCollection<E> implements Collection<E>, Serializable {
      final Collection<E> c;
      final Object mutex;

      SynchronizedCollection(Collection<E> c, Object mutex) {
         this.c = Objects.requireNonNull(c);
         this.mutex = Objects.requireNonNull(mutex);
      }

      @Override
      public int size() {
         synchronized (this.mutex) {
            return this.c.size();
         }
      }

      @Override
      public boolean isEmpty() {
         synchronized (this.mutex) {
            return this.c.isEmpty();
         }
      }

      @Override
      public boolean contains(Object o) {
         synchronized (this.mutex) {
            return this.c.contains(o);
         }
      }

      @Override
      public Object @NotNull [] toArray() {
         synchronized (this.mutex) {
            return this.c.toArray();
         }
      }

      @Override
      public <T> T @NotNull [] toArray(T @NotNull [] a) {
         synchronized (this.mutex) {
            return (T[])this.c.toArray(a);
         }
      }

      @Override
      public <T> T[] toArray(IntFunction<T[]> f) {
         synchronized (this.mutex) {
            return this.c.toArray(f);
         }
      }

      @NotNull
      @Override
      public Iterator<E> iterator() {
         return this.c.iterator();
      }

      @Override
      public boolean add(E e) {
         synchronized (this.mutex) {
            return this.c.add(e);
         }
      }

      @Override
      public boolean remove(Object o) {
         synchronized (this.mutex) {
            return this.c.remove(o);
         }
      }

      @Override
      public boolean containsAll(@NotNull Collection<?> coll) {
         synchronized (this.mutex) {
            return this.c.containsAll(coll);
         }
      }

      @Override
      public boolean addAll(@NotNull Collection<? extends E> coll) {
         synchronized (this.mutex) {
            return this.c.addAll(coll);
         }
      }

      @Override
      public boolean removeAll(@NotNull Collection<?> coll) {
         synchronized (this.mutex) {
            return this.c.removeAll(coll);
         }
      }

      @Override
      public boolean retainAll(@NotNull Collection<?> coll) {
         synchronized (this.mutex) {
            return this.c.retainAll(coll);
         }
      }

      @Override
      public void clear() {
         synchronized (this.mutex) {
            this.c.clear();
         }
      }

      @Override
      public String toString() {
         synchronized (this.mutex) {
            return this.c.toString();
         }
      }

      @Override
      public void forEach(Consumer<? super E> consumer) {
         synchronized (this.mutex) {
            this.c.forEach(consumer);
         }
      }

      @Override
      public boolean removeIf(Predicate<? super E> filter) {
         synchronized (this.mutex) {
            return this.c.removeIf(filter);
         }
      }

      @Override
      public Spliterator<E> spliterator() {
         return this.c.spliterator();
      }

      @Override
      public Stream<E> stream() {
         return this.c.stream();
      }

      @Override
      public Stream<E> parallelStream() {
         return this.c.parallelStream();
      }
   }

   private static class SynchronizedSet<E> extends SynchronizedIdentityHashMap.SynchronizedCollection<E> implements Set<E> {
      SynchronizedSet(Set<E> s, Object mutex) {
         super(s, mutex);
      }

      @Override
      public boolean equals(Object o) {
         if (this == o) {
            return true;
         }

         synchronized (this.mutex) {
            return this.c.equals(o);
         }
      }

      @Override
      public int hashCode() {
         synchronized (this.mutex) {
            return this.c.hashCode();
         }
      }
   }
}
