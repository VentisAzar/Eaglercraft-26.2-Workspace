package com.ibm.asyncutil.iteration;

import com.ibm.asyncutil.util.AsyncCloseable;
import com.ibm.asyncutil.util.Combinators;
import com.ibm.asyncutil.util.Either;
import com.ibm.asyncutil.util.StageSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collector.Characteristics;

public interface AsyncIterator<T> extends AsyncCloseable {
   CompletionStage<Either<AsyncIterator.End, T>> nextStage();

   @Override
   default CompletionStage<Void> close() {
      return StageSupport.voidStage();
   }

   default <U> AsyncIterator<U> thenApply(Function<? super T, ? extends U> fn) {
      return AsyncIterators.thenApplyImpl(this, fn, true, null);
   }

   default <U> AsyncIterator<U> thenApplyAsync(Function<? super T, ? extends U> fn) {
      return AsyncIterators.thenApplyImpl(this, fn, false, null);
   }

   default <U> AsyncIterator<U> thenApplyAsync(Function<? super T, ? extends U> fn, Executor executor) {
      Objects.requireNonNull(executor);
      return AsyncIterators.thenApplyImpl(this, fn, false, executor);
   }

   default <U> AsyncIterator<U> thenCompose(Function<? super T, ? extends CompletionStage<U>> fn) {
      return AsyncIterators.thenComposeImpl(this, fn, true, null);
   }

   default <U> AsyncIterator<U> thenComposeAsync(Function<? super T, ? extends CompletionStage<U>> fn) {
      return AsyncIterators.thenComposeImpl(this, fn, false, null);
   }

   default <U> AsyncIterator<U> thenComposeAsync(Function<? super T, ? extends CompletionStage<U>> fn, Executor executor) {
      Objects.requireNonNull(executor);
      return AsyncIterators.thenComposeImpl(this, fn, false, executor);
   }

   default <U> AsyncIterator<U> thenFlatten(Function<? super T, ? extends AsyncIterator<U>> fn) {
      return concat(this.thenApply((Function<? super T, ? extends AsyncIterator<T>>)fn));
   }

   default <U> AsyncIterator<U> thenFlattenAhead(Function<? super T, ? extends CompletionStage<? extends AsyncIterator<U>>> fn, int executeAhead) {
      Function<Either<AsyncIterator.End, T>, CompletionStage<Either<AsyncIterator.End, AsyncIterator<U>>>> eitherF = nt -> nt.fold(
         stop -> AsyncIterator.End.endStage(), t -> fn.apply(t).thenApply(Either::right)
      );
      AsyncIterator<AsyncIterator<U>> nestedAsyncIterator = new AsyncIterators.PartiallyEagerAsyncIterator<>(this, executeAhead, eitherF, AsyncIterator::close);
      return concat(nestedAsyncIterator);
   }

   default <U> AsyncIterator<U> thenComposeAhead(Function<? super T, ? extends CompletionStage<U>> fn, int executeAhead) {
      Function<Either<AsyncIterator.End, T>, CompletionStage<Either<AsyncIterator.End, U>>> eitherF = nt -> nt.fold(
         stop -> AsyncIterator.End.endStage(), t -> fn.apply(t).thenApply(Either::right)
      );
      return new AsyncIterators.PartiallyEagerAsyncIterator<>(this, executeAhead, eitherF, null);
   }

   default AsyncIterator<T> filter(Predicate<? super T> predicate) {
      final Predicate<Either<AsyncIterator.End, T>> shouldKeepLooking = either -> either.fold(end -> false, predicate.negate()::test);
      return new AsyncIterator<T>() {
         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            return AsyncIterator.this.nextStage()
               .thenCompose(t -> AsyncTrampoline.asyncWhile(shouldKeepLooking, c -> AsyncIterator.this.nextStage(), (Either<AsyncIterator.End, T>)t));
         }

         @Override
         public CompletionStage<Void> close() {
            return AsyncIterator.this.close();
         }
      };
   }

   default <U> AsyncIterator<U> filterApply(Function<? super T, Optional<U>> fn) {
      return this.thenApply(fn).filter(Optional::isPresent).thenApply(Optional::get);
   }

   default <U> AsyncIterator<U> filterCompose(Function<? super T, ? extends CompletionStage<Optional<U>>> fn) {
      return this.thenCompose(fn).filter(Optional::isPresent).thenApply(Optional::get);
   }

   default AsyncIterator<T> take(final long n) {
      return new AsyncIterator<T>() {
         int count = 0;

         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            return ++this.count > n ? AsyncIterator.End.endStage() : AsyncIterator.this.nextStage();
         }

         @Override
         public CompletionStage<Void> close() {
            return AsyncIterator.this.close();
         }
      };
   }

   default AsyncIterator<T> takeWhile(final Predicate<? super T> predicate) {
      return new AsyncIterator<T>() {
         boolean predicateFailed = false;

         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            return AsyncIterator.this.nextStage().thenApply(either -> either.flatMap(t -> {
               if (this.predicateFailed) {
                  return AsyncIterator.End.end();
               } else if (!predicate.test((T)t)) {
                  this.predicateFailed = true;
                  return AsyncIterator.End.end();
               } else {
                  return Either.right((T)t);
               }
            }));
         }

         @Override
         public CompletionStage<Void> close() {
            return AsyncIterator.this.close();
         }
      };
   }

   default AsyncIterator<T> exceptionally(final Function<Throwable, ? extends T> fn) {
      return new AsyncIterator<T>() {
         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            return AsyncIterators.convertSynchronousException(AsyncIterator.this::nextStage).exceptionally(ex -> Either.right((T)fn.apply(ex)));
         }

         @Override
         public CompletionStage<Void> close() {
            return AsyncIterator.this.close();
         }
      };
   }

   default AsyncIterator<T> fuse() {
      return new AsyncIterator<T>() {
         boolean end = false;

         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            return this.end ? AsyncIterator.End.endStage() : AsyncIterator.this.nextStage().thenApply(either -> {
               either.forEach(endMarker -> this.end = true, t -> {});
               return (Either<AsyncIterator.End, T>)either;
            });
         }

         @Override
         public CompletionStage<Void> close() {
            return AsyncIterator.this.close();
         }
      };
   }

   default <A, R> AsyncIterator<R> batch(final Collector<? super T, A, R> collector, final BiPredicate<? super A, ? super T> shouldAddToBatch) {
      return new AsyncIterator<R>() {
         private Either<AsyncIterator.End, T> lastAdvance = null;

         @Override
         public CompletionStage<Either<AsyncIterator.End, R>> nextStage() {
            return this.lastAdvance == null ? AsyncIterator.this.nextStage().thenCompose(eitherT -> {
               this.lastAdvance = (Either<AsyncIterator.End, T>)eitherT;
               return this.collectBatch();
            }) : this.collectBatch();
         }

         @Override
         public CompletionStage<Void> close() {
            return AsyncIterator.this.close();
         }

         private CompletionStage<Either<AsyncIterator.End, R>> collectBatch() {
            return this.lastAdvance.fold(end -> AsyncIterator.End.endStage(), ignoredT -> {
               A batch = collector.supplier().get();
               return AsyncTrampoline.<Either>asyncWhile(eitherT -> eitherT.fold(end -> false, t -> shouldAddToBatch.test(batch, (T)t)), eitherT -> {
                  collector.accumulator().accept(batch, eitherT.fold(end -> {
                     throw new IllegalStateException();
                  }, t -> (T)t));
                  return AsyncIterator.this.nextStage();
               }, this.lastAdvance).thenApply(eitherT -> {
                  this.lastAdvance = (Either<AsyncIterator.End, T>)eitherT;
                  return Either.right(AsyncIterators.finishContainer(batch, collector));
               });
            });
         }
      };
   }

   default <A, R> AsyncIterator<R> batch(final Collector<? super T, A, R> collector, final int batchSize) {
      class CountingCollector
         implements Collector<T, CountingContainer, R>,
         Supplier<CountingContainer>,
         BiConsumer<CountingContainer, T>,
         BinaryOperator<CountingContainer>,
         BiPredicate<CountingContainer, T> {
         private final Supplier<A> parentSupplier = collector.supplier();
         private final BiConsumer<A, ? super T> parentAccumulator = collector.accumulator();
         private final BinaryOperator<A> parentCombiner = collector.combiner();
         private final Set<Characteristics> characteristics;

         CountingCollector() {
            Set<Characteristics> characteristics = EnumSet.copyOf(collector.characteristics());
            characteristics.remove(Characteristics.CONCURRENT);
            characteristics.remove(Characteristics.IDENTITY_FINISH);
            this.characteristics = Collections.unmodifiableSet(characteristics);
         }

         @Override
         public Supplier<CountingContainer> supplier() {
            return this;
         }

         @Override
         public BiConsumer<CountingContainer, T> accumulator() {
            return this;
         }

         @Override
         public BinaryOperator<CountingContainer> combiner() {
            return this;
         }

         @Override
         public Function<CountingContainer, R> finisher() {
            return countingContainer -> AsyncIterators.finishContainer(countingContainer.container, collector);
         }

         @Override
         public Set<Characteristics> characteristics() {
            return this.characteristics;
         }

         public CountingContainer get() {
            return new CountingContainer(this.parentSupplier.get(), 0);
         }

         public void accept(CountingContainer countingContainer, T t) {
            this.parentAccumulator.accept(countingContainer.container, t);
            countingContainer.size++;
         }

         public CountingContainer apply(CountingContainer c1, CountingContainer c2) {
            A combined = this.parentCombiner.apply(c1.container, c2.container);
            if (combined == c1.container) {
               c1.size = c1.size + c2.size;
               return c1;
            } else {
               return new CountingContainer(combined, c1.size + c2.size);
            }
         }

         public boolean test(CountingContainer countingContainer, T t) {
            return countingContainer.size < batchSize;
         }
      }

      CountingCollector counter = new CountingCollector();
      return this.batch(counter, counter);

      class CountingContainer {
         final A container;
         int size;

         public CountingContainer(A container, int size) {
            this.container = container;
            this.size = size;
         }
      }

   }

   default <U> CompletionStage<U> fold(U identity, BiFunction<U, ? super T, U> accumulator) {
      U[] uarr = new Object[]{identity};
      return this.<Object[]>collect(() -> uarr, (u, t) -> uarr[0] = accumulator.apply(uarr[0], t)).thenApply(arr -> (U)arr[0]);
   }

   default CompletionStage<T> fold(T identity, final BinaryOperator<T> accumulator) {
      BiFunction<T, T, T> biAccumulator = new BiFunction<T, T, T>() {
         @Override
         public T apply(T t, T u) {
            return accumulator.apply(t, u);
         }
      };
      return this.fold(identity, biAccumulator);
   }

   default CompletionStage<Void> consume() {
      return AsyncTrampoline.asyncWhile(() -> this.nextStage().thenApply(Either::isRight));
   }

   default <R, A> CompletionStage<R> collect(Collector<? super T, A, R> collector) {
      A container = collector.supplier().get();
      BiConsumer<A, ? super T> acc = collector.accumulator();
      return this.forEach(t -> acc.accept(container, t)).thenApply(ig -> AsyncIterators.finishContainer(container, collector));
   }

   default <R> CompletionStage<R> collect(Supplier<R> supplier, BiConsumer<R, ? super T> accumulator) {
      R container = supplier.get();
      return this.forEach(t -> accumulator.accept(container, t)).thenApply(ig -> container);
   }

   default CompletionStage<Void> forEach(Consumer<? super T> action) {
      return AsyncTrampoline.asyncWhile(() -> this.nextStage().thenApply(eitherT -> {
         eitherT.forEach(ig -> {}, action);
         return eitherT.isRight();
      }));
   }

   default CompletionStage<Optional<T>> find(Predicate<? super T> predicate) {
      CompletionStage<Either<AsyncIterator.End, T>> future = AsyncIterators.convertSynchronousException(this.filter(predicate)::nextStage);
      return future.thenApply(e -> e.right());
   }

   static <T> AsyncIterator<T> concat(Iterator<? extends AsyncIterator<T>> asyncIterators) {
      return !asyncIterators.hasNext() ? empty() : new AsyncIterators.ConcatAsyncIterator<>(asyncIterators);
   }

   static <T> AsyncIterator<T> concat(Collection<? extends AsyncIterator<T>> asyncIterators) {
      final Iterator<? extends AsyncIterator<T>> iter = asyncIterators.iterator();
      return !iter.hasNext() ? empty() : new AsyncIterators.ConcatAsyncIterator<T>(iter) {
         @Override
         public CompletionStage<Void> close() {
            CompletionStage<Void> superClose = super.close();
            if (!iter.hasNext()) {
               return superClose;
            }

            Collection<CompletionStage<Void>> remainingIters = new ArrayList<>();

            do {
               remainingIters.add(iter.next().close());
            } while (iter.hasNext());

            return superClose.thenCombine(Combinators.allOf(remainingIters), (ig1, ig2) -> null);
         }
      };
   }

   static <T> AsyncIterator<T> concat(final AsyncIterator<AsyncIterator<T>> asyncIterators) {
      return new AsyncIterator<T>() {
         AsyncIterator<T> curr = AsyncIterator.empty();

         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            return this.curr == null
               ? AsyncIterator.End.endStage()
               : AsyncIterators.asyncWhileAsyncInitial(
                  either -> !either.isRight() && this.curr != null,
                  either -> either.fold(
                     end -> StageSupport.<Void, Either<AsyncIterator.End, AsyncIterator<T>>>thenComposeOrRecover(
                           AsyncIterators.convertSynchronousException(this.curr::close),
                           (t, throwable) -> throwable == null
                              ? asyncIterators.nextStage()
                              : StageSupport.completedStage(Either.right(AsyncIterators.errorOnce(throwable)))
                        )
                        .thenCompose(nextIt -> {
                           this.curr = nextIt.right().orElse(null);
                           return this.curr != null ? this.curr.nextStage() : AsyncIterator.End.endStage();
                        }),
                     t -> StageSupport.completedStage(either)
                  ),
                  this.curr.nextStage()
               );
         }

         @Override
         public CompletionStage<Void> close() {
            return this.curr == null
               ? asyncIterators.close()
               : StageSupport.thenComposeOrRecover(AsyncIterators.convertSynchronousException(asyncIterators::close), (t, ex) -> {
                  CompletionStage<Void> ret = this.curr.close();
                  if (ex != null) {
                     ret = ret.thenCompose(ig -> StageSupport.exceptionalStage(ex));
                  }

                  return ret;
               });
         }
      };
   }

   static <T, U, V> AsyncIterator<V> zipWith(final AsyncIterator<T> tIt, final AsyncIterator<U> uIt, final BiFunction<? super T, ? super U, V> fn) {
      return new AsyncIterator<V>() {
         @Override
         public CompletionStage<Either<AsyncIterator.End, V>> nextStage() {
            CompletionStage<Either<AsyncIterator.End, T>> tFuture = AsyncIterators.convertSynchronousException(tIt::nextStage);
            CompletionStage<Either<AsyncIterator.End, U>> uFuture = AsyncIterators.convertSynchronousException(uIt::nextStage);
            return tFuture.thenCombine(
               uFuture,
               (et, eu) -> AsyncIterators.zipWith((Either<AsyncIterator.End, T>)et, (Either<AsyncIterator.End, U>)eu, (BiFunction<? super T, ? super U, U>)fn)
            );
         }

         @Override
         public CompletionStage<Void> close() {
            return Combinators.allOf(
               Arrays.asList(AsyncIterators.convertSynchronousException(tIt::close), AsyncIterators.convertSynchronousException(uIt::close))
            );
         }
      };
   }

   static <T> AsyncIterator<T> empty() {
      return (AsyncIterator<T>)AsyncIterators.EMPTY_ITERATOR;
   }

   static <T> AsyncIterator<T> fromIterator(Iterator<? extends T> iterator) {
      return () -> StageSupport.completedStage(iterator.hasNext() ? Either.right((T)iterator.next()) : AsyncIterator.End.end());
   }

   static <T> AsyncIterator<T> once(final T t) {
      return new AsyncIterator<T>() {
         Either<AsyncIterator.End, T> curr = Either.right(t);

         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            Either<AsyncIterator.End, T> prev = this.curr;
            this.curr = AsyncIterator.End.end();
            return StageSupport.completedStage(prev);
         }
      };
   }

   static <T> AsyncIterator<T> error(Throwable ex) {
      CompletionStage<Either<AsyncIterator.End, T>> stage = StageSupport.exceptionalStage(ex);
      return () -> stage;
   }

   static <T> AsyncIterator<T> repeat(T t) {
      CompletionStage<Either<AsyncIterator.End, T>> ret = StageSupport.completedStage(Either.right(t));
      return () -> ret;
   }

   static AsyncIterator<Long> range(final long start, final long end) {
      return start >= end ? empty() : new AsyncIterator<Long>() {
         long counter = start;

         @Override
         public CompletionStage<Either<AsyncIterator.End, Long>> nextStage() {
            return this.counter < end ? StageSupport.completedStage(Either.right(this.counter++)) : AsyncIterator.End.endStage();
         }
      };
   }

   static AsyncIterator<Long> infiniteRange(final long start) {
      return new AsyncIterator<Long>() {
         long counter = start;

         @Override
         public CompletionStage<Either<AsyncIterator.End, Long>> nextStage() {
            return StageSupport.completedStage(Either.right(this.counter++));
         }
      };
   }

   static <T> AsyncIterator<T> unordered(Collection<? extends CompletionStage<T>> stages) {
      int size = stages.size();
      if (size == 0) {
         return empty();
      }

      AtomicInteger count = new AtomicInteger();
      AsyncQueue<Either<Throwable, T>> channel = AsyncQueues.unbounded();

      for (CompletionStage<T> future : stages) {
         future.whenComplete((t, ex) -> {
            Either<Throwable, T> toSend = ex != null ? Either.left(ex) : Either.right((T)t);
            channel.send(toSend);
            if (count.incrementAndGet() == size) {
               channel.terminate();
            }
         });
      }

      return channel.thenCompose(either -> either.fold(StageSupport::exceptionalStage, StageSupport::completedStage));
   }

   static <T> AsyncIterator<T> generate(Supplier<? extends CompletionStage<T>> supplier) {
      return () -> supplier.get().thenApply(Either::right);
   }

   static <T> AsyncIterator<T> supply(Supplier<? extends CompletionStage<Either<AsyncIterator.End, T>>> supplier) {
      return supplier::get;
   }

   static <T> AsyncIterator<T> unfold(final T seed, final Function<? super T, ? extends CompletionStage<Either<AsyncIterator.End, T>>> f) {
      return new AsyncIterator<T>() {
         CompletionStage<Either<AsyncIterator.End, T>> prev = StageSupport.completedStage(Either.right(seed));

         @Override
         public CompletionStage<Either<AsyncIterator.End, T>> nextStage() {
            CompletionStage<Either<AsyncIterator.End, T>> ret = this.prev;
            this.prev = this.prev.thenCompose(nxt -> nxt.fold(end -> AsyncIterator.End.endStage(), f));
            return ret;
         }
      };
   }

   enum End {
      END;

      private static final Either<AsyncIterator.End, ?> ITERATION_END = Either.left(END);
      private static final CompletionStage<? extends Either<AsyncIterator.End, ?>> END_FUTURE = StageSupport.completedStage(ITERATION_END);

      public static <T> Either<AsyncIterator.End, T> end() {
         return (Either<AsyncIterator.End, T>)ITERATION_END;
      }

      public static <T> CompletionStage<Either<AsyncIterator.End, T>> endStage() {
         return (CompletionStage<Either<AsyncIterator.End, T>>)END_FUTURE;
      }

      @Override
      public String toString() {
         return "End of iteration";
      }
   }
}
