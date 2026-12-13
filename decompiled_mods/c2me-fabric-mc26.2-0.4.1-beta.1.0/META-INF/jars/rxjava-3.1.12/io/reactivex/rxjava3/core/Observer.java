package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.disposables.Disposable;

public interface Observer<T> {
   void onSubscribe(@NonNull Disposable d);

   void onNext(@NonNull T t);

   void onError(@NonNull Throwable e);

   void onComplete();
}
