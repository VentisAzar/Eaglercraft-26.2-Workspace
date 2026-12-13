package org.jctools.maps;

import java.util.Map.Entry;

abstract class AbstractEntry<TypeK, TypeV> implements Entry<TypeK, TypeV> {
   protected final TypeK _key;
   protected TypeV _val;

   public AbstractEntry(TypeK key, TypeV val) {
      this._key = key;
      this._val = val;
   }

   public AbstractEntry(Entry<TypeK, TypeV> e) {
      this._key = e.getKey();
      this._val = e.getValue();
   }

   @Override
   public String toString() {
      return this._key + "=" + this._val;
   }

   @Override
   public TypeK getKey() {
      return this._key;
   }

   @Override
   public TypeV getValue() {
      return this._val;
   }

   @Override
   public boolean equals(Object o) {
      if (!(o instanceof Entry)) {
         return false;
      }

      Entry e = (Entry)o;
      return eq(this._key, e.getKey()) && eq(this._val, e.getValue());
   }

   @Override
   public int hashCode() {
      return (this._key == null ? 0 : this._key.hashCode()) ^ (this._val == null ? 0 : this._val.hashCode());
   }

   private static boolean eq(Object o1, Object o2) {
      return o1 == null ? o2 == null : o1.equals(o2);
   }
}
