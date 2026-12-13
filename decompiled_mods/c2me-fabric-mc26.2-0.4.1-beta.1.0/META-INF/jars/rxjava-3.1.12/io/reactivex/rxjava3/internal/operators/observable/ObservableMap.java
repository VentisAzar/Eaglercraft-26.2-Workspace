package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.observers.BasicFuseableObserver;
import java.util.Objects;

public final class ObservableMap<T, U> extends AbstractObservableWithUpstream<T, U> {
   final Function<? super T, ? extends U> function;

   public ObservableMap(ObservableSource<T> source, Function<? super T, ? extends U> function) {
      super(source);
      this.function = function;
   }

   @Override
   public void subscribeActual(Observer<? super U> t) {
      this.source.subscribe(new ObservableMap.MapObserver<>(t, this.function));
   }

   static final class MapObserver<T, U> extends BasicFuseableObserver<T, U> {
      final Function<? super T, ? extends U> mapper;

      MapObserver(Observer<? super U> actual, Function<? super T, ? extends U> mapper) {
         super(actual);
         this.mapper = mapper;
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(null);
            } else {
               U v;
               try {
                  v = Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.");
               } catch (Throwable ex) {
                  this.fail(ex);
                  return;
               }

               this.downstream.onNext(v);
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public U poll() throws Throwable {
         T t = this.qd.poll();
         return t != null ? Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.") : null;
      }
   }
}
