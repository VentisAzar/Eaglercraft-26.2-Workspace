package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Emitter;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.BiConsumer;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.observables.ConnectableObservable;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public final class ObservableInternalHelper {
   private ObservableInternalHelper() {
      throw new IllegalStateException("No instances!");
   }

   public static <T, S> BiFunction<S, Emitter<T>, S> simpleGenerator(Consumer<Emitter<T>> consumer) {
      return new ObservableInternalHelper.SimpleGenerator<>(consumer);
   }

   public static <T, S> BiFunction<S, Emitter<T>, S> simpleBiGenerator(BiConsumer<S, Emitter<T>> consumer) {
      return new ObservableInternalHelper.SimpleBiGenerator<>(consumer);
   }

   public static <T, U> Function<T, ObservableSource<T>> itemDelay(final Function<? super T, ? extends ObservableSource<U>> itemDelay) {
      return new ObservableInternalHelper.ItemDelayFunction<>(itemDelay);
   }

   public static <T> Consumer<T> observerOnNext(Observer<T> observer) {
      return new ObservableInternalHelper.ObserverOnNext<>(observer);
   }

   public static <T> Consumer<Throwable> observerOnError(Observer<T> observer) {
      return new ObservableInternalHelper.ObserverOnError<>(observer);
   }

   public static <T> Action observerOnComplete(Observer<T> observer) {
      return new ObservableInternalHelper.ObserverOnComplete<>(observer);
   }

   public static <T, U, R> Function<T, ObservableSource<R>> flatMapWithCombiner(
      final Function<? super T, ? extends ObservableSource<? extends U>> mapper, final BiFunction<? super T, ? super U, ? extends R> combiner
   ) {
      return new ObservableInternalHelper.FlatMapWithCombinerOuter<>(combiner, mapper);
   }

   public static <T, U> Function<T, ObservableSource<U>> flatMapIntoIterable(final Function<? super T, ? extends Iterable<? extends U>> mapper) {
      return new ObservableInternalHelper.FlatMapIntoIterable<>(mapper);
   }

   public static <T> Supplier<ConnectableObservable<T>> replaySupplier(final Observable<T> parent) {
      return new ObservableInternalHelper.ReplaySupplier<>(parent);
   }

   public static <T> Supplier<ConnectableObservable<T>> replaySupplier(final Observable<T> parent, final int bufferSize, boolean eagerTruncate) {
      return new ObservableInternalHelper.BufferedReplaySupplier<>(parent, bufferSize, eagerTruncate);
   }

   public static <T> Supplier<ConnectableObservable<T>> replaySupplier(
      final Observable<T> parent, final int bufferSize, final long time, final TimeUnit unit, final Scheduler scheduler, boolean eagerTruncate
   ) {
      return new ObservableInternalHelper.BufferedTimedReplaySupplier<>(parent, bufferSize, time, unit, scheduler, eagerTruncate);
   }

   public static <T> Supplier<ConnectableObservable<T>> replaySupplier(
      final Observable<T> parent, final long time, final TimeUnit unit, final Scheduler scheduler, boolean eagerTruncate
   ) {
      return new ObservableInternalHelper.TimedReplayCallable<>(parent, time, unit, scheduler, eagerTruncate);
   }

   static final class BufferedReplaySupplier<T> implements Supplier<ConnectableObservable<T>> {
      final Observable<T> parent;
      final int bufferSize;
      final boolean eagerTruncate;

      BufferedReplaySupplier(Observable<T> parent, int bufferSize, boolean eagerTruncate) {
         this.parent = parent;
         this.bufferSize = bufferSize;
         this.eagerTruncate = eagerTruncate;
      }

      public ConnectableObservable<T> get() {
         return this.parent.replay(this.bufferSize, this.eagerTruncate);
      }
   }

   static final class BufferedTimedReplaySupplier<T> implements Supplier<ConnectableObservable<T>> {
      final Observable<T> parent;
      final int bufferSize;
      final long time;
      final TimeUnit unit;
      final Scheduler scheduler;
      final boolean eagerTruncate;

      BufferedTimedReplaySupplier(Observable<T> parent, int bufferSize, long time, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
         this.parent = parent;
         this.bufferSize = bufferSize;
         this.time = time;
         this.unit = unit;
         this.scheduler = scheduler;
         this.eagerTruncate = eagerTruncate;
      }

      public ConnectableObservable<T> get() {
         return this.parent.replay(this.bufferSize, this.time, this.unit, this.scheduler, this.eagerTruncate);
      }
   }

   static final class FlatMapIntoIterable<T, U> implements Function<T, ObservableSource<U>> {
      private final Function<? super T, ? extends Iterable<? extends U>> mapper;

      FlatMapIntoIterable(Function<? super T, ? extends Iterable<? extends U>> mapper) {
         this.mapper = mapper;
      }

      public ObservableSource<U> apply(T t) throws Throwable {
         return new ObservableFromIterable(Objects.requireNonNull((Iterable<? extends T>)this.mapper.apply(t), "The mapper returned a null Iterable"));
      }
   }

   static final class FlatMapWithCombinerInner<U, R, T> implements Function<U, R> {
      private final BiFunction<? super T, ? super U, ? extends R> combiner;
      private final T t;

      FlatMapWithCombinerInner(BiFunction<? super T, ? super U, ? extends R> combiner, T t) {
         this.combiner = combiner;
         this.t = t;
      }

      @Override
      public R apply(U w) throws Throwable {
         return (R)this.combiner.apply(this.t, w);
      }
   }

   static final class FlatMapWithCombinerOuter<T, R, U> implements Function<T, ObservableSource<R>> {
      private final BiFunction<? super T, ? super U, ? extends R> combiner;
      private final Function<? super T, ? extends ObservableSource<? extends U>> mapper;

      FlatMapWithCombinerOuter(BiFunction<? super T, ? super U, ? extends R> combiner, Function<? super T, ? extends ObservableSource<? extends U>> mapper) {
         this.combiner = combiner;
         this.mapper = mapper;
      }

      public ObservableSource<R> apply(final T t) throws Throwable {
         ObservableSource<U> u = Objects.requireNonNull((ObservableSource<U>)this.mapper.apply(t), "The mapper returned a null ObservableSource");
         return new ObservableMap<>(u, new ObservableInternalHelper.FlatMapWithCombinerInner<>(this.combiner, t));
      }
   }

   static final class ItemDelayFunction<T, U> implements Function<T, ObservableSource<T>> {
      final Function<? super T, ? extends ObservableSource<U>> itemDelay;

      ItemDelayFunction(Function<? super T, ? extends ObservableSource<U>> itemDelay) {
         this.itemDelay = itemDelay;
      }

      public ObservableSource<T> apply(final T v) throws Throwable {
         ObservableSource<U> o = Objects.requireNonNull((ObservableSource<U>)this.itemDelay.apply(v), "The itemDelay returned a null ObservableSource");
         return new ObservableTake<>(o, 1L).map(Functions.justFunction(v)).defaultIfEmpty(v);
      }
   }

   enum MapToInt implements Function<Object, Object> {
      INSTANCE;

      @Override
      public Object apply(Object t) {
         return 0;
      }
   }

   static final class ObserverOnComplete<T> implements Action {
      final Observer<T> observer;

      ObserverOnComplete(Observer<T> observer) {
         this.observer = observer;
      }

      @Override
      public void run() {
         this.observer.onComplete();
      }
   }

   static final class ObserverOnError<T> implements Consumer<Throwable> {
      final Observer<T> observer;

      ObserverOnError(Observer<T> observer) {
         this.observer = observer;
      }

      public void accept(Throwable v) {
         this.observer.onError(v);
      }
   }

   static final class ObserverOnNext<T> implements Consumer<T> {
      final Observer<T> observer;

      ObserverOnNext(Observer<T> observer) {
         this.observer = observer;
      }

      @Override
      public void accept(T v) {
         this.observer.onNext(v);
      }
   }

   static final class ReplaySupplier<T> implements Supplier<ConnectableObservable<T>> {
      private final Observable<T> parent;

      ReplaySupplier(Observable<T> parent) {
         this.parent = parent;
      }

      public ConnectableObservable<T> get() {
         return this.parent.replay();
      }
   }

   static final class SimpleBiGenerator<T, S> implements BiFunction<S, Emitter<T>, S> {
      final BiConsumer<S, Emitter<T>> consumer;

      SimpleBiGenerator(BiConsumer<S, Emitter<T>> consumer) {
         this.consumer = consumer;
      }

      public S apply(S t1, Emitter<T> t2) throws Throwable {
         this.consumer.accept(t1, t2);
         return t1;
      }
   }

   static final class SimpleGenerator<T, S> implements BiFunction<S, Emitter<T>, S> {
      final Consumer<Emitter<T>> consumer;

      SimpleGenerator(Consumer<Emitter<T>> consumer) {
         this.consumer = consumer;
      }

      public S apply(S t1, Emitter<T> t2) throws Throwable {
         this.consumer.accept(t2);
         return t1;
      }
   }

   static final class TimedReplayCallable<T> implements Supplier<ConnectableObservable<T>> {
      final Observable<T> parent;
      final long time;
      final TimeUnit unit;
      final Scheduler scheduler;
      final boolean eagerTruncate;

      TimedReplayCallable(Observable<T> parent, long time, TimeUnit unit, Scheduler scheduler, boolean eagerTruncate) {
         this.parent = parent;
         this.time = time;
         this.unit = unit;
         this.scheduler = scheduler;
         this.eagerTruncate = eagerTruncate;
      }

      public ConnectableObservable<T> get() {
         return this.parent.replay(this.time, this.unit, this.scheduler, this.eagerTruncate);
      }
   }
}
