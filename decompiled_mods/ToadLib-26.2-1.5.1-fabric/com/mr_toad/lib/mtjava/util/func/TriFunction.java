package com.mr_toad.lib.mtjava.util.func;

@FunctionalInterface
public interface TriFunction<T, R, K, C> {
   C apply(T var1, R var2, K var3);
}
