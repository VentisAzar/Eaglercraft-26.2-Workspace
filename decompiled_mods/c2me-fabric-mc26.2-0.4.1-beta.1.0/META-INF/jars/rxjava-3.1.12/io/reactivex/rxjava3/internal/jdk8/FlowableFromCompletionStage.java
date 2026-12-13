package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.internal.subscriptions.DeferredScalarSubscription;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import org.reactivestreams.Subscriber;

public final class FlowableFromCompletionStage<T> extends Flowable<T> {
   final CompletionStage<T> stage;

   public FlowableFromCompletionStage(CompletionStage<T> stage) {
      this.stage = stage;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference = new FlowableFromCompletionStage.BiConsumerAtomicReference<>();
      FlowableFromCompletionStage.CompletionStageHandler<T> handler = new FlowableFromCompletionStage.CompletionStageHandler<>(s, whenReference);
      whenReference.lazySet(handler);
      s.onSubscribe(handler);
      this.stage.whenComplete(whenReference);
   }

   static final class BiConsumerAtomicReference<T> extends AtomicReference<BiConsumer<T, Throwable>> implements BiConsumer<T, Throwable> {
      private static final long serialVersionUID = 45838553147237545L;

      public void accept(T t, Throwable u) {
         BiConsumer<T, Throwable> biConsumer = this.get();
         if (biConsumer != null) {
            biConsumer.accept(t, u);
         }
      }
   }

   static final class CompletionStageHandler<T> extends DeferredScalarSubscription<T> implements BiConsumer<T, Throwable> {
      private static final long serialVersionUID = 4665335664328839859L;
      final FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference;

      CompletionStageHandler(Subscriber<? super T> downstream, FlowableFromCompletionStage.BiConsumerAtomicReference<T> whenReference) {
         super(downstream);
         this.whenReference = whenReference;
      }

      public void accept(T item, Throwable error) {
         if (error != null) {
            this.downstream.onError(error);
         } else if (item != null) {
            this.complete(item);
         } else {
            this.downstream.onError(new NullPointerException("The CompletionStage terminated with null."));
         }
      }

      @Override
      public void cancel() {
         super.cancel();
         this.whenReference.set(null);
      }
   }
}
