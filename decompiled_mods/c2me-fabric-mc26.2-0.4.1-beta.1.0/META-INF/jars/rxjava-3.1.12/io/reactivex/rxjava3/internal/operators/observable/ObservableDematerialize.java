package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Notification;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;

public final class ObservableDematerialize<T, R> extends AbstractObservableWithUpstream<T, R> {
   final Function<? super T, ? extends Notification<R>> selector;

   public ObservableDematerialize(ObservableSource<T> source, Function<? super T, ? extends Notification<R>> selector) {
      super(source);
      this.selector = selector;
   }

   @Override
   public void subscribeActual(Observer<? super R> observer) {
      this.source.subscribe(new ObservableDematerialize.DematerializeObserver<>(observer, this.selector));
   }

   static final class DematerializeObserver<T, R> implements Observer<T>, Disposable {
      final Observer<? super R> downstream;
      final Function<? super T, ? extends Notification<R>> selector;
      boolean done;
      Disposable upstream;

      DematerializeObserver(Observer<? super R> downstream, Function<? super T, ? extends Notification<R>> selector) {
         this.downstream = downstream;
         this.selector = selector;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void dispose() {
         this.upstream.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.upstream.isDisposed();
      }

      @Override
      public void onNext(T item) {
         if (this.done) {
            if (item instanceof Notification) {
               Notification<?> notification = (Notification<?>)item;
               if (notification.isOnError()) {
                  RxJavaPlugins.onError(notification.getError());
               }
            }
         } else {
            Notification<R> notification;
            try {
               notification = Objects.requireNonNull((Notification<R>)this.selector.apply(item), "The selector returned a null Notification");
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               this.upstream.dispose();
               this.onError(ex);
               return;
            }

            if (notification.isOnError()) {
               this.upstream.dispose();
               this.onError(notification.getError());
            } else if (notification.isOnComplete()) {
               this.upstream.dispose();
               this.onComplete();
            } else {
               this.downstream.onNext(notification.getValue());
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            this.downstream.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.downstream.onComplete();
         }
      }
   }
}
