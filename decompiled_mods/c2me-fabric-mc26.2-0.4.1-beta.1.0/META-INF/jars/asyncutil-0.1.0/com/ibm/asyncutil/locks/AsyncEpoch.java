package com.ibm.asyncutil.locks;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public interface AsyncEpoch {
   Optional<AsyncEpoch.EpochToken> enter();

   CompletionStage<Boolean> terminate();

   boolean isTerminated();

   CompletionStage<Void> awaitCompletion();

   static AsyncEpoch newUncontendedEpoch() {
      return new AsyncEpochImpl();
   }

   static AsyncEpoch newContendedEpoch() {
      return new StripedEpoch();
   }

   static AsyncEpoch newEpoch() {
      return new StripedEpoch();
   }

   static AsyncEpoch newTerminatedEpoch() {
      return TerminatedEpoch.INSTANCE;
   }

   interface EpochToken extends AutoCloseable {
      @Override
      void close();
   }
}
