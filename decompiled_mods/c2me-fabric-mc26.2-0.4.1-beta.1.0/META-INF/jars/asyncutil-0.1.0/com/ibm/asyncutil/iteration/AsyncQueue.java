package com.ibm.asyncutil.iteration;

import java.util.Optional;

public interface AsyncQueue<T> extends AsyncIterator<T> {
   boolean send(T var1);

   void terminate();

   Optional<T> poll();
}
