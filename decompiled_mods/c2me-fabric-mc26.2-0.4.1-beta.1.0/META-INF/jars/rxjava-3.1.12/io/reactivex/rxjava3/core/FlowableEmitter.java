package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Cancellable;

public interface FlowableEmitter<T> extends Emitter<T> {
   void setDisposable(@Nullable Disposable d);

   void setCancellable(@Nullable Cancellable c);

   long requested();

   boolean isCancelled();

   @NonNull
   FlowableEmitter<T> serialize();

   boolean tryOnError(@NonNull Throwable t);
}
