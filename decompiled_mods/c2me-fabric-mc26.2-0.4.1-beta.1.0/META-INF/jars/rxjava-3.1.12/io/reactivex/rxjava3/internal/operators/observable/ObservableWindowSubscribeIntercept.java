package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.subjects.Subject;
import java.util.concurrent.atomic.AtomicBoolean;

final class ObservableWindowSubscribeIntercept<T> extends Observable<T> {
   final Subject<T> window;
   final AtomicBoolean once;

   ObservableWindowSubscribeIntercept(Subject<T> source) {
      this.window = source;
      this.once = new AtomicBoolean();
   }

   @Override
   protected void subscribeActual(Observer<? super T> s) {
      this.window.subscribe(s);
      this.once.set(true);
   }

   boolean tryAbandon() {
      return !this.once.get() && this.once.compareAndSet(false, true);
   }
}
