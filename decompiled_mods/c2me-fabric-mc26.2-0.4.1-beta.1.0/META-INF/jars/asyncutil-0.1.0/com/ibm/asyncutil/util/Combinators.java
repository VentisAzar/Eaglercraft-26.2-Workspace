package com.ibm.asyncutil.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Collector.Characteristics;

public class Combinators {
   private static final int MAX_DEPENDANT_DEPTH = 256;

   private Combinators() {
   }

   public static CompletionStage<Void> allOf(Collection<? extends CompletionStage<?>> stages) {
      final Iterator<? extends CompletionStage<?>> backingIt = stages.iterator();
      int size = stages.size();
      Iterator<? extends CompletionStage<?>> it = size > 256 ? new Iterator<CompletionStage<?>>() {
         @Override
         public boolean hasNext() {
            return backingIt.hasNext();
         }

         public CompletionStage<?> next() {
            return backingIt.next().toCompletableFuture();
         }
      } : backingIt;
      return allOfImpl(it);
   }

   private static CompletionStage<Void> allOfImpl(Iterator<? extends CompletionStage<?>> it) {
      CompletionStage<Void> accumulator = StageSupport.voidStage();

      while (it.hasNext()) {
         accumulator = accumulator.thenCombine((CompletionStage<?>)it.next(), (l, r) -> null);
      }

      return accumulator;
   }

   public static <T> CompletionStage<Collection<T>> collect(Collection<? extends CompletionStage<T>> stages) {
      return collect(stages, Collectors.toCollection(() -> new ArrayList<>(stages.size())));
   }

   private static <T, A, R> CompletionStage<R> collectImpl(Iterator<? extends CompletionStage<T>> it, Collector<? super T, A, R> collector) {
      CompletionStage<A> acc = StageSupport.completedStage(collector.supplier().get());
      BiConsumer<A, ? super T> accFun = collector.accumulator();

      while (it.hasNext()) {
         acc = acc.thenCombine((CompletionStage<? extends T>)it.next(), (a, t) -> {
            accFun.accept((A)a, t);
            return (A)a;
         });
      }

      return (CompletionStage<R>)(collector.characteristics().contains(Characteristics.IDENTITY_FINISH) ? acc : acc.thenApply(collector.finisher()));
   }

   public static <T, A, R> CompletionStage<R> collect(Collection<? extends CompletionStage<T>> stages, Collector<? super T, A, R> collector) {
      int size = stages.size();
      final Iterator<? extends CompletionStage<T>> backingIt = stages.iterator();
      Iterator<? extends CompletionStage<T>> it = size > 256 ? new Iterator<CompletionStage<T>>() {
         @Override
         public boolean hasNext() {
            return backingIt.hasNext();
         }

         public CompletionStage<T> next() {
            return backingIt.next().toCompletableFuture();
         }
      } : backingIt;
      return collectImpl(it, collector);
   }

   public static <K, V> CompletionStage<Map<K, V>> keyedAll(Map<K, ? extends CompletionStage<V>> stageMap) {
      return allOf(stageMap.values())
         .thenApply(ignore -> stageMap.entrySet().stream().collect(Collectors.toMap(e -> e.getKey(), e -> e.getValue().toCompletableFuture().join())));
   }
}
