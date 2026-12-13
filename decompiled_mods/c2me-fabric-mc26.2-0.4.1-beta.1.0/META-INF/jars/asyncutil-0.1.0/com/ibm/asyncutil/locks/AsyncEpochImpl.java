package com.ibm.asyncutil.locks;

import com.ibm.asyncutil.util.StageSupport;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

class AsyncEpochImpl extends AbstractSimpleEpoch implements AsyncEpoch {
   private final CompletableFuture<Boolean> future = new CompletableFuture<>();

   @Override
   public Optional<AsyncEpoch.EpochToken> enter() {
      return this.internalEnter() == AbstractSimpleEpoch.Status.NORMAL ? Optional.of(this) : Optional.empty();
   }

   @Override
   public CompletionStage<Boolean> terminate() {
      return this.internalTerminate() == AbstractSimpleEpoch.Status.NORMAL ? this.future : this.future.thenApply(ignore -> false);
   }

   @Override
   void onCleared() {
      this.future.complete(true);
   }

   @Override
   public CompletionStage<Void> awaitCompletion() {
      return StageSupport.voided(this.future);
   }
}
