package io.reactivex.rxjava3.operators;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;

public interface SimpleQueue<T> {
   boolean offer(@NonNull T value);

   boolean offer(@NonNull T v1, @NonNull T v2);

   @Nullable
   T poll() throws Throwable;

   boolean isEmpty();

   void clear();
}
