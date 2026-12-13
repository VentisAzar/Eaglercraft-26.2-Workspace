package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.functions.Function;
import java.util.stream.Stream;

public final class SingleFlattenStreamAsObservable<T, R> extends Observable<R> {
   final Single<T> source;
   final Function<? super T, ? extends Stream<? extends R>> mapper;

   public SingleFlattenStreamAsObservable(Single<T> source, Function<? super T, ? extends Stream<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(@NonNull Observer<? super R> s) {
      this.source.subscribe(new MaybeFlattenStreamAsObservable.FlattenStreamMultiObserver<>(s, this.mapper));
   }
}
