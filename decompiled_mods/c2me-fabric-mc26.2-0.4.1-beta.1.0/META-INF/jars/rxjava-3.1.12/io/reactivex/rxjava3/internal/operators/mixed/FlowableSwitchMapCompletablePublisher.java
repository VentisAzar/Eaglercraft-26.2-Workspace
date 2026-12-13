package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.CompletableSource;
import io.reactivex.rxjava3.functions.Function;
import org.reactivestreams.Publisher;

public final class FlowableSwitchMapCompletablePublisher<T> extends Completable {
   final Publisher<T> source;
   final Function<? super T, ? extends CompletableSource> mapper;
   final boolean delayErrors;

   public FlowableSwitchMapCompletablePublisher(Publisher<T> source, Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(CompletableObserver observer) {
      this.source.subscribe(new FlowableSwitchMapCompletable.SwitchMapCompletableObserver<>(observer, this.mapper, this.delayErrors));
   }
}
