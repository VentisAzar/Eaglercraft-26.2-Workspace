package io.reactivex.rxjava3.internal.operators.parallel;

import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class ParallelFromArray<T> extends ParallelFlowable<T> {
   final Publisher<T>[] sources;

   public ParallelFromArray(Publisher<T>[] sources) {
      this.sources = sources;
   }

   @Override
   public int parallelism() {
      return this.sources.length;
   }

   @Override
   public void subscribe(Subscriber<? super T>[] subscribers) {
      subscribers = RxJavaPlugins.onSubscribe(this, subscribers);
      if (this.validate(subscribers)) {
         int n = subscribers.length;

         for (int i = 0; i < n; i++) {
            this.sources[i].subscribe(subscribers[i]);
         }
      }
   }
}
