package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;

public interface Emitter<T> {
   void onNext(@NonNull T value);

   void onError(@NonNull Throwable error);

   void onComplete();
}
