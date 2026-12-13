package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.observers.BasicFuseableObserver;

public final class ObservableFilter<T> extends AbstractObservableWithUpstream<T, T> {
   final Predicate<? super T> predicate;

   public ObservableFilter(ObservableSource<T> source, Predicate<? super T> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   public void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableFilter.FilterObserver<>(observer, this.predicate));
   }

   static final class FilterObserver<T> extends BasicFuseableObserver<T, T> {
      final Predicate<? super T> filter;

      FilterObserver(Observer<? super T> actual, Predicate<? super T> filter) {
         super(actual);
         this.filter = filter;
      }

      @Override
      public void onNext(T t) {
         if (this.sourceMode == 0) {
            boolean b;
            try {
               b = this.filter.test(t);
            } catch (Throwable e) {
               this.fail(e);
               return;
            }

            if (b) {
               this.downstream.onNext(t);
            }
         } else {
            this.downstream.onNext(null);
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v;
         do {
            v = this.qd.poll();
         } while (v != null && !this.filter.test(v));

         return v;
      }
   }
}
