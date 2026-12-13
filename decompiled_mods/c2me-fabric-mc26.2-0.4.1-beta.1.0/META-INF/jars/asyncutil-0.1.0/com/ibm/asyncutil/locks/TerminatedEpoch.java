package com.ibm.asyncutil.locks;

import com.ibm.asyncutil.util.StageSupport;
import java.util.Optional;
import java.util.concurrent.CompletionStage;

class TerminatedEpoch implements AsyncEpoch {
   static final TerminatedEpoch INSTANCE = new TerminatedEpoch();

   private TerminatedEpoch() {
   }

   @Override
   public Optional<AsyncEpoch.EpochToken> enter() {
      return Optional.empty();
   }

   @Override
   public CompletionStage<Boolean> terminate() {
      return StageSupport.completedStage(false);
   }

   @Override
   public boolean isTerminated() {
      return true;
   }

   @Override
   public CompletionStage<Void> awaitCompletion() {
      return StageSupport.voidStage();
   }
}
