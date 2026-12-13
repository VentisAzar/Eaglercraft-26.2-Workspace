package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;

public final class MaybeFromCompletionStage<T> extends Maybe<T> {
   final CompletionStage<T> stage;

   public MaybeFromCompletionStage(CompletionStage<T> stage) {
      this.stage = stage;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference = new FlowableFromCompletionStage.BiConsumerAtomicReference<>();
      MaybeFromCompletionStage.CompletionStageHandler<T> handler = new MaybeFromCompletionStage.CompletionStageHandler<>(observer, whenReference);
      whenReference.lazySet(handler);
      observer.onSubscribe(handler);
      this.stage.whenComplete(whenReference);
   }

   static final class CompletionStageHandler<T> implements Disposable, BiConsumer<T, Throwable> {
      final MaybeObserver<? super T> downstream;
      final FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference;

      CompletionStageHandler(MaybeObserver<? super T> downstream, FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference) {
         this.downstream = downstream;
         this.whenReference = whenReference;
      }

      public void accept(T item, Throwable error) {
         if (error != null) {
            this.downstream.onError(error);
         } else if (item != null) {
            this.downstream.onSuccess(item);
         } else {
            this.downstream.onComplete();
         }
      }

      @Override
      public void dispose() {
         this.whenReference.set(null);
      }

      @Override
      public boolean isDisposed() {
         return this.whenReference.get() == null;
      }
   }
}
