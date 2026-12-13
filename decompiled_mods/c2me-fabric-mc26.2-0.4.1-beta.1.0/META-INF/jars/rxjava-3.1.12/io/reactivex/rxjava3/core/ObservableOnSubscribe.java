package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;

@FunctionalInterface
public interface ObservableOnSubscribe<T> {
   void subscribe(@NonNull ObservableEmitter<T> emitter) throws Throwable;
}
