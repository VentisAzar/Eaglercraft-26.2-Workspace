package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.functions.BiPredicate;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.observers.BasicFuseableObserver;

public final class ObservableDistinctUntilChanged<T, K> extends AbstractObservableWithUpstream<T, T> {
   final Function<? super T, K> keySelector;
   final BiPredicate<? super K, ? super K> comparer;

   public ObservableDistinctUntilChanged(ObservableSource<T> source, Function<? super T, K> keySelector, BiPredicate<? super K, ? super K> comparer) {
      super(source);
      this.keySelector = keySelector;
      this.comparer = comparer;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.source.subscribe(new ObservableDistinctUntilChanged.DistinctUntilChangedObserver<>(observer, this.keySelector, this.comparer));
   }

   static final class DistinctUntilChangedObserver<T, K> extends BasicFuseableObserver<T, T> {
      final Function<? super T, K> keySelector;
      final BiPredicate<? super K, ? super K> comparer;
      K last;
      boolean hasValue;

      DistinctUntilChangedObserver(Observer<? super T> actual, Function<? super T, K> keySelector, BiPredicate<? super K, ? super K> comparer) {
         super(actual);
         this.keySelector = keySelector;
         this.comparer = comparer;
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(t);
            } else {
               try {
                  K key = this.keySelector.apply(t);
                  if (this.hasValue) {
                     boolean equal = this.comparer.test(this.last, key);
                     this.last = key;
                     if (equal) {
                        return;
                     }
                  } else {
                     this.hasValue = true;
                     this.last = key;
                  }
               } catch (Throwable ex) {
                  this.fail(ex);
                  return;
               }

               this.downstream.onNext(t);
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         while (true) {
            T v = this.qd.poll();
            if (v == null) {
               return null;
            }

            K key = this.keySelector.apply(v);
            if (!this.hasValue) {
               this.hasValue = true;
               this.last = key;
               return v;
            }

            if (!this.comparer.test(this.last, key)) {
               this.last = key;
               return v;
            }

            this.last = key;
         }
      }
   }
}
