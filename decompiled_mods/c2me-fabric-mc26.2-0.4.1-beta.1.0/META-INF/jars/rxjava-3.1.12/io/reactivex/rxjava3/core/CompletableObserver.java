package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.disposables.Disposable;

public interface CompletableObserver {
   void onSubscribe(@NonNull Disposable d);

   void onComplete();

   void onError(@NonNull Throwable e);
}
