package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.observables.ConnectableObservable;
import java.util.concurrent.atomic.AtomicInteger;

public final class ObservableAutoConnect<T> extends Observable<T> {
   final ConnectableObservable<? extends T> source;
   final int numberOfObservers;
   final Consumer<? super Disposable> connection;
   final AtomicInteger clients;

   public ObservableAutoConnect(ConnectableObservable<? extends T> source, int numberOfObservers, Consumer<? super Disposable> connection) {
      this.source = source;
      this.numberOfObservers = numberOfObservers;
      this.connection = connection;
      this.clients = new AtomicInteger();
   }

   @Override
   public void subscribeActual(Observer<? super T> child) {
      this.source.subscribe(child);
      if (this.clients.incrementAndGet() == this.numberOfObservers) {
         this.source.connect(this.connection);
      }
   }
}
