package io.reactivex.rxjava3.internal.util;

import io.reactivex.rxjava3.core.Observer;

public interface ObservableQueueDrain<T, U> {
   boolean cancelled();

   boolean done();

   Throwable error();

   boolean enter();

   int leave(int m);

   void accept(Observer<? super U> a, T v);
}
