package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;

public final class SingleFromCompletionStage<T> extends Single<T> {
   final CompletionStage<T> stage;

   public SingleFromCompletionStage(CompletionStage<T> stage) {
      this.stage = stage;
   }

   @Override
   protected void subscribeActual(SingleObserver<? super T> observer) {
      FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference = new FlowableFromCompletionStage.BiConsumerAtomicReference<>();
      SingleFromCompletionStage.CompletionStageHandler<T> handler = new SingleFromCompletionStage.CompletionStageHandler<>(observer, whenReference);
      whenReference.lazySet(handler);
      observer.onSubscribe(handler);
      this.stage.whenComplete(whenReference);
   }

   static final class CompletionStageHandler<T> implements Disposable, BiConsumer<T, Throwable> {
      final SingleObserver<? super T> downstream;
      final FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference;

      CompletionStageHandler(SingleObserver<? super T> downstream, FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference) {
         this.downstream = downstream;
         this.whenReference = whenReference;
      }

      public void accept(T item, Throwable error) {
         if (error != null) {
            this.downstream.onError(error);
         } else if (item != null) {
            this.downstream.onSuccess(item);
         } else {
            this.downstream.onError(new NullPointerException("The CompletionStage terminated with null."));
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
