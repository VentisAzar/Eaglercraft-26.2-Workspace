package org.jctools.maps;

import java.io.Serializable;
import java.util.AbstractSet;
import java.util.Iterator;

public class NonBlockingHashSet<E> extends AbstractSet<E> implements Serializable {
   private static final Object V = "";
   private final NonBlockingHashMap<E, Object> _map = new NonBlockingHashMap<>();

   @Override
   public boolean add(E o) {
      return this._map.putIfAbsent(o, V) == null;
   }

   @Override
   public boolean contains(Object o) {
      return this._map.containsKey(o);
   }

   public E get(E o) {
      return this._map.getk(o);
   }

   @Override
   public boolean remove(Object o) {
      return this._map.remove(o) == V;
   }

   @Override
   public int size() {
      return this._map.size();
   }

   @Override
   public void clear() {
      this._map.clear();
   }

   @Override
   public Iterator<E> iterator() {
      return this._map.keySet().iterator();
   }
}
