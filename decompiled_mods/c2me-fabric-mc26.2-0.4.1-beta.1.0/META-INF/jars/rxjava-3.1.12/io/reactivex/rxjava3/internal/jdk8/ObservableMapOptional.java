package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.observers.BasicFuseableObserver;
import java.util.Objects;
import java.util.Optional;

public final class ObservableMapOptional<T, R> extends Observable<R> {
   final Observable<T> source;
   final Function<? super T, Optional<? extends R>> mapper;

   public ObservableMapOptional(Observable<T> source, Function<? super T, Optional<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      this.source.subscribe(new ObservableMapOptional.MapOptionalObserver<>(observer, this.mapper));
   }

   static final class MapOptionalObserver<T, R> extends BasicFuseableObserver<T, R> {
      final Function<? super T, Optional<? extends R>> mapper;

      MapOptionalObserver(Observer<? super R> downstream, Function<? super T, Optional<? extends R>> mapper) {
         super(downstream);
         this.mapper = mapper;
      }

      @Override
      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(null);
            } else {
               Optional<? extends R> result;
               try {
                  result = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null Optional");
               } catch (Throwable ex) {
                  this.fail(ex);
                  return;
               }

               if (result.isPresent()) {
                  this.downstream.onNext((R)result.get());
               }
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Override
      public R poll() throws Throwable {
         Optional<? extends R> result;
         do {
            T item = this.qd.poll();
            if (item == null) {
               return null;
            }

            result = Objects.requireNonNull(this.mapper.apply(item), "The mapper returned a null Optional");
         } while (!result.isPresent());

         return (R)result.get();
      }
   }
}
