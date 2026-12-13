package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Cancellable;

public interface ObservableEmitter<T> extends Emitter<T> {
   void setDisposable(@Nullable Disposable d);

   void setCancellable(@Nullable Cancellable c);

   boolean isDisposed();

   @NonNull
   ObservableEmitter<T> serialize();

   boolean tryOnError(@NonNull Throwable t);
}
