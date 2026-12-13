package com.ibm.asyncutil.locks;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class AsyncFunnel<T> {
   private final AtomicReference<CompletionStage<T>> current = new AtomicReference<>(null);

   public CompletionStage<T> doOrGet(Supplier<CompletionStage<T>> action) {
      CompletableFuture<T> newFuture;
      do {
         CompletionStage<T> oldFuture = this.current.get();
         if (oldFuture != null) {
            return oldFuture;
         }
      } while (!this.current.compareAndSet(null, newFuture = new CompletableFuture<>()));

      CompletableFuture<T> finalRef = newFuture;
      return action.get().whenComplete((t, ex) -> {
         this.current.set(null);
         if (ex != null) {
            finalRef.completeExceptionally(ex);
         } else {
            finalRef.complete((T)t);
         }
      });
   }
}
