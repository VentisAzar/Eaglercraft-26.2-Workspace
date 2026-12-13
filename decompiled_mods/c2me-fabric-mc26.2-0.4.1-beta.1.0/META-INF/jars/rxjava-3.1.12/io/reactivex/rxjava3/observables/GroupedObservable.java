package io.reactivex.rxjava3.observables;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observable;

public abstract class GroupedObservable<K, T> extends Observable<T> {
   final K key;

   protected GroupedObservable(@Nullable K key) {
      this.key = key;
   }

   @Nullable
   public K getKey() {
      return this.key;
   }
}
