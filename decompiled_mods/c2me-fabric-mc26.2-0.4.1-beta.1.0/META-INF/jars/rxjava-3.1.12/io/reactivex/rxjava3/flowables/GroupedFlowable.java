package io.reactivex.rxjava3.flowables;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;

public abstract class GroupedFlowable<K, T> extends Flowable<T> {
   final K key;

   protected GroupedFlowable(@Nullable K key) {
      this.key = key;
   }

   @Nullable
   public K getKey() {
      return this.key;
   }
}
