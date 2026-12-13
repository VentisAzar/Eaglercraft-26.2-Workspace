package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.flowables.ConnectableFlowable;
import io.reactivex.rxjava3.functions.Consumer;
import java.util.concurrent.atomic.AtomicInteger;
import org.reactivestreams.Subscriber;

public final class FlowableAutoConnect<T> extends Flowable<T> {
   final ConnectableFlowable<? extends T> source;
   final int numberOfSubscribers;
   final Consumer<? super Disposable> connection;
   final AtomicInteger clients;

   public FlowableAutoConnect(ConnectableFlowable<? extends T> source, int numberOfSubscribers, Consumer<? super Disposable> connection) {
      this.source = source;
      this.numberOfSubscribers = numberOfSubscribers;
      this.connection = connection;
      this.clients = new AtomicInteger();
   }

   @Override
   public void subscribeActual(Subscriber<? super T> child) {
      this.source.subscribe(child);
      if (this.clients.incrementAndGet() == this.numberOfSubscribers) {
         this.source.connect(this.connection);
      }
   }
}
