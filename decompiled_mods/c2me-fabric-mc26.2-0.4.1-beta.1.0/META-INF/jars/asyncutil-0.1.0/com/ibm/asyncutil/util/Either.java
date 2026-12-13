package com.ibm.asyncutil.util;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

public interface Either<L, R> {
   default boolean isLeft() {
      return this.fold(left -> true, right -> false);
   }

   default boolean isRight() {
      return this.fold(left -> false, right -> true);
   }

   <V> V fold(Function<? super L, ? extends V> var1, Function<? super R, ? extends V> var2);

   default void forEach(Consumer<? super L> leftConsumer, Consumer<? super R> rightConsumer) {
      this.fold(left -> {
         leftConsumer.accept((L)left);
         return null;
      }, right -> {
         rightConsumer.accept((R)right);
         return null;
      });
   }

   default <A, B> Either<A, B> map(Function<? super L, ? extends A> leftFn, Function<? super R, ? extends B> rightFn) {
      return this.fold(left -> left((A)leftFn.apply(left)), right -> right((B)rightFn.apply(right)));
   }

   default <V> Either<L, V> map(Function<? super R, ? extends V> fn) {
      return this.fold(Either::left, r -> right((V)fn.apply(r)));
   }

   default <V> Either<L, V> flatMap(Function<? super R, ? extends Either<L, V>> f) {
      return this.fold(Either::left, f);
   }

   default Optional<L> left() {
      return this.fold(Optional::of, r -> Optional.empty());
   }

   default Optional<R> right() {
      return this.fold(l -> Optional.empty(), Optional::of);
   }

   static <A, B> Either<A, B> left(final A a) {
      return (Either<L, V>)(new Either<A, B>() {
         @Override
         public <V> V fold(Function<? super A, ? extends V> leftFn, Function<? super B, ? extends V> rightFn) {
            return (V)leftFn.apply(a);
         }

         @Override
         public String toString() {
            return a == null ? "Left (null type): null" : String.format("Left (%s): %s", a.getClass(), a);
         }
      });
   }

   static <A, B> Either<A, B> right(final B b) {
      return new Either<A, B>() {
         @Override
         public <V> V fold(Function<? super A, ? extends V> leftFn, Function<? super B, ? extends V> rightFn) {
            return (V)rightFn.apply(b);
         }

         @Override
         public String toString() {
            return b == null ? "Right (null type): null" : String.format("Right (%s): %s", b.getClass(), b);
         }
      };
   }
}
