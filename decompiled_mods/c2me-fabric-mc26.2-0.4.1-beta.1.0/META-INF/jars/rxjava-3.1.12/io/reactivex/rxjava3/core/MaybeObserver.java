package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.disposables.Disposable;

public interface MaybeObserver<T> {
   void onSubscribe(@NonNull Disposable d);

   void onSuccess(@NonNull T t);

   void onError(@NonNull Throwable e);

   void onComplete();
}
