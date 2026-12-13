package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.internal.fuseable.HasUpstreamObservableSource;

abstract class AbstractObservableWithUpstream<T, U> extends Observable<U> implements HasUpstreamObservableSource<T> {
   protected final ObservableSource<T> source;

   AbstractObservableWithUpstream(ObservableSource<T> source) {
      this.source = source;
   }

   @Override
   public final ObservableSource<T> source() {
      return this.source;
   }
}
