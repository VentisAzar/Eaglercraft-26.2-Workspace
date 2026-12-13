package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Cancellable;

public interface MaybeEmitter<T> {
   void onSuccess(@NonNull T t);

   void onError(@NonNull Throwable t);

   void onComplete();

   void setDisposable(@Nullable Disposable d);

   void setCancellable(@Nullable Cancellable c);

   boolean isDisposed();

   boolean tryOnError(@NonNull Throwable t);
}
