package com.ibm.asyncutil.iteration;

import java.util.Optional;
import java.util.concurrent.CompletionStage;

public interface BoundedAsyncQueue<T> extends AsyncIterator<T> {
   CompletionStage<Boolean> send(T var1);

   CompletionStage<Void> terminate();

   Optional<T> poll();
}
