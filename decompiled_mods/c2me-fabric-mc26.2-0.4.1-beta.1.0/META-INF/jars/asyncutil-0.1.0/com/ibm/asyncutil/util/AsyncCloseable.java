package com.ibm.asyncutil.util;

import java.util.concurrent.CompletionStage;

@FunctionalInterface
public interface AsyncCloseable {
   CompletionStage<Void> close();
}
