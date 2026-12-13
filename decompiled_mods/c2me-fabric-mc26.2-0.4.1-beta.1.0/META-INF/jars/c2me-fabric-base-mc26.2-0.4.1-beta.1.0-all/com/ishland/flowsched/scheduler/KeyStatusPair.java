package com.ishland.flowsched.scheduler;

import java.util.Objects;

public final class KeyStatusPair<K, V, Ctx> {
   private final K key;
   private final ItemStatus<K, V, Ctx> status;

   public KeyStatusPair(K key, ItemStatus<K, V, Ctx> status) {
      this.key = key;
      this.status = status;
   }

   public K key() {
      return this.key;
   }

   public ItemStatus<K, V, Ctx> status() {
      return this.status;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      } else if (obj != null && obj.getClass() == this.getClass()) {
         KeyStatusPair that = (KeyStatusPair)obj;
         return Objects.equals(this.key, that.key) && Objects.equals(this.status, that.status);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      int result = 1;
      result = 31 * result + this.key.hashCode();
      return 31 * result + this.status.hashCode();
   }

   @Override
   public String toString() {
      return "KeyStatusPair[key=" + this.key + ", status=" + this.status + "]";
   }
}
