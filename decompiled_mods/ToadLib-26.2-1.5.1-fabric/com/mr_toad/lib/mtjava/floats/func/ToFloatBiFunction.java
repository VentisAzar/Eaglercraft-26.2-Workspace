package com.mr_toad.lib.mtjava.floats.func;

@FunctionalInterface
public interface ToFloatBiFunction<T, U> {
   float applyAsFloat(T var1, U var2);
}
