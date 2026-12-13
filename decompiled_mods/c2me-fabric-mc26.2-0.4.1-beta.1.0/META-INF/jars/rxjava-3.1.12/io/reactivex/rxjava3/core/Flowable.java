package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.BackpressureKind;
import io.reactivex.rxjava3.annotations.BackpressureSupport;
import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.Experimental;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.annotations.SchedulerSupport;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.disposables.DisposableContainer;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.flowables.ConnectableFlowable;
import io.reactivex.rxjava3.flowables.GroupedFlowable;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.BiConsumer;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.BiPredicate;
import io.reactivex.rxjava3.functions.BooleanSupplier;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Function3;
import io.reactivex.rxjava3.functions.Function4;
import io.reactivex.rxjava3.functions.Function5;
import io.reactivex.rxjava3.functions.Function6;
import io.reactivex.rxjava3.functions.Function7;
import io.reactivex.rxjava3.functions.Function8;
import io.reactivex.rxjava3.functions.Function9;
import io.reactivex.rxjava3.functions.LongConsumer;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import io.reactivex.rxjava3.internal.jdk8.FlowableCollectWithCollectorSingle;
import io.reactivex.rxjava3.internal.jdk8.FlowableFirstStageSubscriber;
import io.reactivex.rxjava3.internal.jdk8.FlowableFlatMapStream;
import io.reactivex.rxjava3.internal.jdk8.FlowableFromCompletionStage;
import io.reactivex.rxjava3.internal.jdk8.FlowableFromStream;
import io.reactivex.rxjava3.internal.jdk8.FlowableLastStageSubscriber;
import io.reactivex.rxjava3.internal.jdk8.FlowableMapOptional;
import io.reactivex.rxjava3.internal.jdk8.FlowableSingleStageSubscriber;
import io.reactivex.rxjava3.internal.operators.flowable.BlockingFlowableIterable;
import io.reactivex.rxjava3.internal.operators.flowable.BlockingFlowableLatest;
import io.reactivex.rxjava3.internal.operators.flowable.BlockingFlowableMostRecent;
import io.reactivex.rxjava3.internal.operators.flowable.BlockingFlowableNext;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableAllSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableAmb;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableAnySingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableBlockingSubscribe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableBuffer;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableBufferBoundary;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableBufferExactBoundary;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableBufferTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableCache;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableCollectSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableCombineLatest;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatArray;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatMap;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatMapEager;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatMapEagerPublisher;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatMapScheduler;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatWithCompletable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatWithMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableConcatWithSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableCountSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableCreate;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDebounce;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDebounceTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDefer;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDelay;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDelaySubscriptionOther;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDematerialize;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDetach;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDistinct;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDistinctUntilChanged;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDoAfterNext;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDoFinally;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDoOnEach;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableDoOnLifecycle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableElementAtMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableElementAtSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableEmpty;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableError;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFilter;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlatMap;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlatMapCompletableCompletable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlatMapMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlatMapSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFlattenIterable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromAction;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromArray;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromCallable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromCompletable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromFuture;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromIterable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromObservable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromPublisher;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromRunnable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableFromSupplier;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableGenerate;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableGroupBy;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableGroupJoin;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableHide;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableIgnoreElements;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableIgnoreElementsCompletable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableInternalHelper;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableInterval;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableIntervalRange;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableJoin;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableJust;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableLastMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableLastSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableLift;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableMap;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableMapNotification;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableMaterialize;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableMergeWithCompletable;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableMergeWithMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableMergeWithSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableNever;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableObserveOn;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureBuffer;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureBufferStrategy;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureDrop;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureError;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureLatest;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureReduce;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnBackpressureReduceWith;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnErrorComplete;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnErrorNext;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableOnErrorReturn;
import io.reactivex.rxjava3.internal.operators.flowable.FlowablePublish;
import io.reactivex.rxjava3.internal.operators.flowable.FlowablePublishMulticast;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRange;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRangeLong;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableReduceMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableReduceSeedSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableReduceWithSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRepeat;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRepeatUntil;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRepeatWhen;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableReplay;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRetryBiPredicate;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRetryPredicate;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRetryWhen;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSamplePublisher;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSampleTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableScalarXMap;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableScan;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableScanSeed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSequenceEqualSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSerialized;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSingleMaybe;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSingleSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSkip;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSkipLast;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSkipLastTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSkipUntil;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSkipWhile;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSubscribeOn;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSwitchIfEmpty;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableSwitchMap;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTake;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTakeLast;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTakeLastOne;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTakeLastTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTakeUntil;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTakeUntilPredicate;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTakeWhile;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableThrottleFirstTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableThrottleLatest;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTimeInterval;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTimeout;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTimeoutTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableTimer;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableToListSingle;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableUnsubscribeOn;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableUsing;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableWindow;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableWindowBoundary;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableWindowBoundarySelector;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableWindowTimed;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableWithLatestFrom;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableWithLatestFromMany;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableZip;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableZipIterable;
import io.reactivex.rxjava3.internal.operators.maybe.MaybeToFlowable;
import io.reactivex.rxjava3.internal.operators.mixed.FlowableConcatMapCompletable;
import io.reactivex.rxjava3.internal.operators.mixed.FlowableConcatMapMaybe;
import io.reactivex.rxjava3.internal.operators.mixed.FlowableConcatMapSingle;
import io.reactivex.rxjava3.internal.operators.mixed.FlowableSwitchMapCompletable;
import io.reactivex.rxjava3.internal.operators.mixed.FlowableSwitchMapMaybe;
import io.reactivex.rxjava3.internal.operators.mixed.FlowableSwitchMapSingle;
import io.reactivex.rxjava3.internal.operators.observable.ObservableFromPublisher;
import io.reactivex.rxjava3.internal.operators.single.SingleToFlowable;
import io.reactivex.rxjava3.internal.schedulers.ImmediateThinScheduler;
import io.reactivex.rxjava3.internal.subscribers.BlockingFirstSubscriber;
import io.reactivex.rxjava3.internal.subscribers.BlockingLastSubscriber;
import io.reactivex.rxjava3.internal.subscribers.DisposableAutoReleaseSubscriber;
import io.reactivex.rxjava3.internal.subscribers.ForEachWhileSubscriber;
import io.reactivex.rxjava3.internal.subscribers.FutureSubscriber;
import io.reactivex.rxjava3.internal.subscribers.LambdaSubscriber;
import io.reactivex.rxjava3.internal.subscribers.StrictSubscriber;
import io.reactivex.rxjava3.internal.util.ArrayListSupplier;
import io.reactivex.rxjava3.internal.util.ErrorMode;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.HashMapSupplier;
import io.reactivex.rxjava3.operators.ScalarSupplier;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.schedulers.Timed;
import io.reactivex.rxjava3.subscribers.SafeSubscriber;
import io.reactivex.rxjava3.subscribers.TestSubscriber;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Spliterators;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collector;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public abstract class Flowable<T> implements Publisher<T> {
   static final int BUFFER_SIZE = Math.max(1, Integer.getInteger("rx3.buffer-size", 128));

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> amb(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      Objects.requireNonNull(sources, "sources is null");
      return RxJavaPlugins.onAssembly(new FlowableAmb<>(null, sources));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> ambArray(@NonNull Publisher<? extends T>... sources) {
      Objects.requireNonNull(sources, "sources is null");
      int len = sources.length;
      if (len == 0) {
         return empty();
      } else {
         return len == 1 ? fromPublisher(sources[0]) : RxJavaPlugins.onAssembly(new FlowableAmb<>(sources, null));
      }
   }

   @CheckReturnValue
   public static int bufferSize() {
      return BUFFER_SIZE;
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatestArray(@NonNull Publisher<? extends T>[] sources, @NonNull Function<? super Object[], ? extends R> combiner) {
      return combineLatestArray(sources, combiner, bufferSize());
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatestArray(
      @NonNull Publisher<? extends T>[] sources, @NonNull Function<? super Object[], ? extends R> combiner, int bufferSize
   ) {
      Objects.requireNonNull(sources, "sources is null");
      if (sources.length == 0) {
         return empty();
      }

      Objects.requireNonNull(combiner, "combiner is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableCombineLatest<>(sources, combiner, bufferSize, false));
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatest(
      @NonNull Iterable<? extends Publisher<? extends T>> sources, @NonNull Function<? super Object[], ? extends R> combiner
   ) {
      return combineLatest(sources, combiner, bufferSize());
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatest(
      @NonNull Iterable<? extends Publisher<? extends T>> sources, @NonNull Function<? super Object[], ? extends R> combiner, int bufferSize
   ) {
      Objects.requireNonNull(sources, "sources is null");
      Objects.requireNonNull(combiner, "combiner is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableCombineLatest<>(sources, combiner, bufferSize, false));
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatestArrayDelayError(
      @NonNull Publisher<? extends T>[] sources, @NonNull Function<? super Object[], ? extends R> combiner
   ) {
      return combineLatestArrayDelayError(sources, combiner, bufferSize());
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatestArrayDelayError(
      @NonNull Publisher<? extends T>[] sources, @NonNull Function<? super Object[], ? extends R> combiner, int bufferSize
   ) {
      Objects.requireNonNull(sources, "sources is null");
      Objects.requireNonNull(combiner, "combiner is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return sources.length == 0 ? empty() : RxJavaPlugins.onAssembly(new FlowableCombineLatest<>(sources, combiner, bufferSize, true));
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatestDelayError(
      @NonNull Iterable<? extends Publisher<? extends T>> sources, @NonNull Function<? super Object[], ? extends R> combiner
   ) {
      return combineLatestDelayError(sources, combiner, bufferSize());
   }

   @SchedulerSupport("none")
   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T, R> Flowable<R> combineLatestDelayError(
      @NonNull Iterable<? extends Publisher<? extends T>> sources, @NonNull Function<? super Object[], ? extends R> combiner, int bufferSize
   ) {
      Objects.requireNonNull(sources, "sources is null");
      Objects.requireNonNull(combiner, "combiner is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableCombineLatest<>(sources, combiner, bufferSize, true));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1, @NonNull Publisher<? extends T2> source2, @NonNull BiFunction<? super T1, ? super T2, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(new Publisher[]{source1, source2}, Functions.toFunction(combiner), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Function3<? super T1, ? super T2, ? super T3, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(new Publisher[]{source1, source2, source3}, Functions.toFunction(combiner), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Function4<? super T1, ? super T2, ? super T3, ? super T4, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(new Publisher[]{source1, source2, source3, source4}, Functions.toFunction(combiner), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Function5<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(new Publisher[]{source1, source2, source3, source4, source5}, Functions.toFunction(combiner), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Function6<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(new Publisher[]{source1, source2, source3, source4, source5, source6}, Functions.toFunction(combiner), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, T7, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Publisher<? extends T7> source7,
      @NonNull Function7<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(source7, "source7 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(new Publisher[]{source1, source2, source3, source4, source5, source6, source7}, Functions.toFunction(combiner), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, T7, T8, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Publisher<? extends T7> source7,
      @NonNull Publisher<? extends T8> source8,
      @NonNull Function8<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(source7, "source7 is null");
      Objects.requireNonNull(source8, "source8 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(
         new Publisher[]{source1, source2, source3, source4, source5, source6, source7, source8}, Functions.toFunction(combiner), bufferSize()
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, T7, T8, T9, R> Flowable<R> combineLatest(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Publisher<? extends T7> source7,
      @NonNull Publisher<? extends T8> source8,
      @NonNull Publisher<? extends T9> source9,
      @NonNull Function9<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8, ? super T9, ? extends R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(source7, "source7 is null");
      Objects.requireNonNull(source8, "source8 is null");
      Objects.requireNonNull(source9, "source9 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return combineLatestArray(
         new Publisher[]{source1, source2, source3, source4, source5, source6, source7, source8, source9}, Functions.toFunction(combiner), bufferSize()
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concat(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      Objects.requireNonNull(sources, "sources is null");
      return fromIterable(sources).concatMapDelayError(Functions.identity(), false, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concat(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return concat(sources, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concat(@NonNull Publisher<? extends Publisher<? extends T>> sources, int prefetch) {
      return fromPublisher(sources).concatMap(Functions.identity(), prefetch);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concat(@NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      return concatArray(source1, source2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concat(
      @NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2, @NonNull Publisher<? extends T> source3
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      return concatArray(source1, source2, source3);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concat(
      @NonNull Publisher<? extends T> source1,
      @NonNull Publisher<? extends T> source2,
      @NonNull Publisher<? extends T> source3,
      @NonNull Publisher<? extends T> source4
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      return concatArray(source1, source2, source3, source4);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> concatArray(@NonNull Publisher<? extends T>... sources) {
      Objects.requireNonNull(sources, "sources is null");
      if (sources.length == 0) {
         return empty();
      } else {
         return sources.length == 1 ? fromPublisher(sources[0]) : RxJavaPlugins.onAssembly(new FlowableConcatArray<>(sources, false));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> concatArrayDelayError(@NonNull Publisher<? extends T>... sources) {
      Objects.requireNonNull(sources, "sources is null");
      if (sources.length == 0) {
         return empty();
      } else {
         return sources.length == 1 ? fromPublisher(sources[0]) : RxJavaPlugins.onAssembly(new FlowableConcatArray<>(sources, true));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> concatArrayEager(@NonNull Publisher<? extends T>... sources) {
      return concatArrayEager(bufferSize(), bufferSize(), sources);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> concatArrayEager(int maxConcurrency, int prefetch, @NonNull Publisher<? extends T>... sources) {
      Objects.requireNonNull(sources, "sources is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(
         new FlowableConcatMapEager<>(new FlowableFromArray<>(sources), Functions.identity(), maxConcurrency, prefetch, ErrorMode.IMMEDIATE)
      );
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> concatArrayEagerDelayError(@NonNull Publisher<? extends T>... sources) {
      return concatArrayEagerDelayError(bufferSize(), bufferSize(), sources);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> concatArrayEagerDelayError(int maxConcurrency, int prefetch, @NonNull Publisher<? extends T>... sources) {
      return fromArray(sources).concatMapEagerDelayError(Functions.identity(), true, maxConcurrency, prefetch);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatDelayError(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      Objects.requireNonNull(sources, "sources is null");
      return fromIterable(sources).concatMapDelayError(Functions.identity());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return concatDelayError(sources, bufferSize(), true);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources, int prefetch, boolean tillTheEnd) {
      return fromPublisher(sources).concatMapDelayError(Functions.identity(), tillTheEnd, prefetch);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEager(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      return concatEager(sources, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEager(@NonNull Iterable<? extends Publisher<? extends T>> sources, int maxConcurrency, int prefetch) {
      Objects.requireNonNull(sources, "sources is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(
         new FlowableConcatMapEager<>(new FlowableFromIterable<>(sources), Functions.identity(), maxConcurrency, prefetch, ErrorMode.BOUNDARY)
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEager(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return concatEager(sources, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEager(@NonNull Publisher<? extends Publisher<? extends T>> sources, int maxConcurrency, int prefetch) {
      Objects.requireNonNull(sources, "sources is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapEagerPublisher<>(sources, Functions.identity(), maxConcurrency, prefetch, ErrorMode.IMMEDIATE));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEagerDelayError(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      return concatEagerDelayError(sources, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEagerDelayError(@NonNull Iterable<? extends Publisher<? extends T>> sources, int maxConcurrency, int prefetch) {
      Objects.requireNonNull(sources, "sources is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(
         new FlowableConcatMapEager<>(new FlowableFromIterable<>(sources), Functions.identity(), maxConcurrency, prefetch, ErrorMode.END)
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEagerDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return concatEagerDelayError(sources, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> concatEagerDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources, int maxConcurrency, int prefetch) {
      Objects.requireNonNull(sources, "sources is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapEagerPublisher<>(sources, Functions.identity(), maxConcurrency, prefetch, ErrorMode.END));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> create(@NonNull FlowableOnSubscribe<T> source, @NonNull BackpressureStrategy mode) {
      Objects.requireNonNull(source, "source is null");
      Objects.requireNonNull(mode, "mode is null");
      return RxJavaPlugins.onAssembly(new FlowableCreate<>(source, mode));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> defer(@NonNull Supplier<? extends Publisher<? extends T>> supplier) {
      Objects.requireNonNull(supplier, "supplier is null");
      return RxJavaPlugins.onAssembly(new FlowableDefer<>(supplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> empty() {
      return RxJavaPlugins.onAssembly((Flowable<T>)FlowableEmpty.INSTANCE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> error(@NonNull Supplier<? extends Throwable> supplier) {
      Objects.requireNonNull(supplier, "supplier is null");
      return RxJavaPlugins.onAssembly(new FlowableError<>(supplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> error(@NonNull Throwable throwable) {
      Objects.requireNonNull(throwable, "throwable is null");
      return error(Functions.justSupplier(throwable));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public static <T> Flowable<T> fromAction(@NonNull Action action) {
      Objects.requireNonNull(action, "action is null");
      return RxJavaPlugins.onAssembly(new FlowableFromAction<>(action));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> fromArray(@NonNull T... items) {
      Objects.requireNonNull((T)items, "items is null");
      if (items.length == 0) {
         return empty();
      } else {
         return items.length == 1 ? just(items[0]) : RxJavaPlugins.onAssembly(new FlowableFromArray<>(items));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromCallable(@NonNull Callable<? extends T> callable) {
      Objects.requireNonNull(callable, "callable is null");
      return RxJavaPlugins.onAssembly(new FlowableFromCallable<>(callable));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public static <T> Flowable<T> fromCompletable(@NonNull CompletableSource completableSource) {
      Objects.requireNonNull(completableSource, "completableSource is null");
      return RxJavaPlugins.onAssembly(new FlowableFromCompletable<>(completableSource));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromFuture(@NonNull Future<? extends T> future) {
      Objects.requireNonNull(future, "future is null");
      return RxJavaPlugins.onAssembly(new FlowableFromFuture<>(future, 0L, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromFuture(@NonNull Future<? extends T> future, long timeout, @NonNull TimeUnit unit) {
      Objects.requireNonNull(future, "future is null");
      Objects.requireNonNull(unit, "unit is null");
      return RxJavaPlugins.onAssembly(new FlowableFromFuture<>(future, timeout, unit));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromIterable(@NonNull Iterable<? extends T> source) {
      Objects.requireNonNull(source, "source is null");
      return RxJavaPlugins.onAssembly(new FlowableFromIterable<>(source));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T> Flowable<T> fromMaybe(@NonNull MaybeSource<T> maybe) {
      Objects.requireNonNull(maybe, "maybe is null");
      return RxJavaPlugins.onAssembly(new MaybeToFlowable<>(maybe));
   }

   @BackpressureSupport(BackpressureKind.SPECIAL)
   @CheckReturnValue
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromObservable(@NonNull ObservableSource<T> source, @NonNull BackpressureStrategy strategy) {
      Objects.requireNonNull(source, "source is null");
      Objects.requireNonNull(strategy, "strategy is null");
      Flowable<T> f = new FlowableFromObservable<>(source);
      switch (strategy) {
         case DROP:
            return f.onBackpressureDrop();
         case LATEST:
            return f.onBackpressureLatest();
         case MISSING:
            return f;
         case ERROR:
            return RxJavaPlugins.onAssembly(new FlowableOnBackpressureError<>(f));
         default:
            return f.onBackpressureBuffer();
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromPublisher(@NonNull Publisher<? extends T> publisher) {
      if (publisher instanceof Flowable) {
         return RxJavaPlugins.onAssembly((Flowable<T>)publisher);
      }

      Objects.requireNonNull(publisher, "publisher is null");
      return RxJavaPlugins.onAssembly(new FlowableFromPublisher<>(publisher));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public static <T> Flowable<T> fromRunnable(@NonNull Runnable run) {
      Objects.requireNonNull(run, "run is null");
      return RxJavaPlugins.onAssembly(new FlowableFromRunnable<>(run));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public static <T> Flowable<T> fromSingle(@NonNull SingleSource<T> source) {
      Objects.requireNonNull(source, "source is null");
      return RxJavaPlugins.onAssembly(new SingleToFlowable<>(source));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromSupplier(@NonNull Supplier<? extends T> supplier) {
      Objects.requireNonNull(supplier, "supplier is null");
      return RxJavaPlugins.onAssembly(new FlowableFromSupplier<>(supplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> generate(@NonNull Consumer<Emitter<T>> generator) {
      Objects.requireNonNull(generator, "generator is null");
      return generate(Functions.nullSupplier(), FlowableInternalHelper.simpleGenerator(generator), Functions.emptyConsumer());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T, S> Flowable<T> generate(@NonNull Supplier<S> initialState, @NonNull BiConsumer<S, Emitter<T>> generator) {
      Objects.requireNonNull(generator, "generator is null");
      return generate(initialState, FlowableInternalHelper.simpleBiGenerator(generator), Functions.emptyConsumer());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T, S> Flowable<T> generate(
      @NonNull Supplier<S> initialState, @NonNull BiConsumer<S, Emitter<T>> generator, @NonNull Consumer<? super S> disposeState
   ) {
      Objects.requireNonNull(generator, "generator is null");
      return generate(initialState, FlowableInternalHelper.simpleBiGenerator(generator), disposeState);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T, S> Flowable<T> generate(@NonNull Supplier<S> initialState, @NonNull BiFunction<S, Emitter<T>, S> generator) {
      return generate(initialState, generator, Functions.emptyConsumer());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T, S> Flowable<T> generate(
      @NonNull Supplier<S> initialState, @NonNull BiFunction<S, Emitter<T>, S> generator, @NonNull Consumer<? super S> disposeState
   ) {
      Objects.requireNonNull(initialState, "initialState is null");
      Objects.requireNonNull(generator, "generator is null");
      Objects.requireNonNull(disposeState, "disposeState is null");
      return RxJavaPlugins.onAssembly(new FlowableGenerate<>(initialState, generator, disposeState));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public static Flowable<Long> interval(long initialDelay, long period, @NonNull TimeUnit unit) {
      return interval(initialDelay, period, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public static Flowable<Long> interval(long initialDelay, long period, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableInterval(Math.max(0L, initialDelay), Math.max(0L, period), unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public static Flowable<Long> interval(long period, @NonNull TimeUnit unit) {
      return interval(period, period, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public static Flowable<Long> interval(long period, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return interval(period, period, unit, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public static Flowable<Long> intervalRange(long start, long count, long initialDelay, long period, @NonNull TimeUnit unit) {
      return intervalRange(start, count, initialDelay, period, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public static Flowable<Long> intervalRange(long start, long count, long initialDelay, long period, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      if (count < 0L) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      }

      if (count == 0L) {
         return empty().delay(initialDelay, unit, scheduler);
      }

      long end = start + (count - 1L);
      if (start > 0L && end < 0L) {
         throw new IllegalArgumentException("Overflow! start + count is bigger than Long.MAX_VALUE");
      }

      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableIntervalRange(start, end, Math.max(0L, initialDelay), Math.max(0L, period), unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item) {
      Objects.requireNonNull(item, "item is null");
      return RxJavaPlugins.onAssembly(new FlowableJust<>(item));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      return fromArray(item1, item2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      return fromArray(item1, item2, item3);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      return fromArray(item1, item2, item3, item4);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4, T item5) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      Objects.requireNonNull(item5, "item5 is null");
      return fromArray(item1, item2, item3, item4, item5);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4, T item5, T item6) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      Objects.requireNonNull(item5, "item5 is null");
      Objects.requireNonNull(item6, "item6 is null");
      return fromArray(item1, item2, item3, item4, item5, item6);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4, T item5, T item6, T item7) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      Objects.requireNonNull(item5, "item5 is null");
      Objects.requireNonNull(item6, "item6 is null");
      Objects.requireNonNull(item7, "item7 is null");
      return fromArray(item1, item2, item3, item4, item5, item6, item7);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4, T item5, T item6, T item7, T item8) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      Objects.requireNonNull(item5, "item5 is null");
      Objects.requireNonNull(item6, "item6 is null");
      Objects.requireNonNull(item7, "item7 is null");
      Objects.requireNonNull(item8, "item8 is null");
      return fromArray(item1, item2, item3, item4, item5, item6, item7, item8);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4, T item5, T item6, T item7, T item8, T item9) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      Objects.requireNonNull(item5, "item5 is null");
      Objects.requireNonNull(item6, "item6 is null");
      Objects.requireNonNull(item7, "item7 is null");
      Objects.requireNonNull(item8, "item8 is null");
      Objects.requireNonNull(item9, "item9 is null");
      return fromArray(item1, item2, item3, item4, item5, item6, item7, item8, item9);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> just(T item1, T item2, T item3, T item4, T item5, T item6, T item7, T item8, T item9, T item10) {
      Objects.requireNonNull(item1, "item1 is null");
      Objects.requireNonNull(item2, "item2 is null");
      Objects.requireNonNull(item3, "item3 is null");
      Objects.requireNonNull(item4, "item4 is null");
      Objects.requireNonNull(item5, "item5 is null");
      Objects.requireNonNull(item6, "item6 is null");
      Objects.requireNonNull(item7, "item7 is null");
      Objects.requireNonNull(item8, "item8 is null");
      Objects.requireNonNull(item9, "item9 is null");
      Objects.requireNonNull(item10, "item10 is null");
      return fromArray(item1, item2, item3, item4, item5, item6, item7, item8, item9, item10);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(@NonNull Iterable<? extends Publisher<? extends T>> sources, int maxConcurrency, int bufferSize) {
      return fromIterable(sources).flatMap(Functions.identity(), false, maxConcurrency, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> mergeArray(int maxConcurrency, int bufferSize, @NonNull Publisher<? extends T>... sources) {
      return fromArray(sources).flatMap(Functions.identity(), false, maxConcurrency, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      return fromIterable(sources).flatMap(Functions.identity());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(@NonNull Iterable<? extends Publisher<? extends T>> sources, int maxConcurrency) {
      return fromIterable(sources).flatMap(Functions.identity(), maxConcurrency);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return merge(sources, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(@NonNull Publisher<? extends Publisher<? extends T>> sources, int maxConcurrency) {
      return fromPublisher(sources).flatMap(Functions.identity(), maxConcurrency);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> mergeArray(@NonNull Publisher<? extends T>... sources) {
      return fromArray(sources).flatMap(Functions.identity(), sources.length);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(@NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      return fromArray(source1, source2).flatMap(Functions.identity(), false, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(
      @NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2, @NonNull Publisher<? extends T> source3
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      return fromArray(source1, source2, source3).flatMap(Functions.identity(), false, 3);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> merge(
      @NonNull Publisher<? extends T> source1,
      @NonNull Publisher<? extends T> source2,
      @NonNull Publisher<? extends T> source3,
      @NonNull Publisher<? extends T> source4
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      return fromArray(source1, source2, source3, source4).flatMap(Functions.identity(), false, 4);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(@NonNull Iterable<? extends Publisher<? extends T>> sources) {
      return fromIterable(sources).flatMap(Functions.identity(), true);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(@NonNull Iterable<? extends Publisher<? extends T>> sources, int maxConcurrency, int bufferSize) {
      return fromIterable(sources).flatMap(Functions.identity(), true, maxConcurrency, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> mergeArrayDelayError(int maxConcurrency, int bufferSize, @NonNull Publisher<? extends T>... sources) {
      return fromArray(sources).flatMap(Functions.identity(), true, maxConcurrency, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(@NonNull Iterable<? extends Publisher<? extends T>> sources, int maxConcurrency) {
      return fromIterable(sources).flatMap(Functions.identity(), true, maxConcurrency);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return mergeDelayError(sources, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources, int maxConcurrency) {
      return fromPublisher(sources).flatMap(Functions.identity(), true, maxConcurrency);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T> Flowable<T> mergeArrayDelayError(@NonNull Publisher<? extends T>... sources) {
      return fromArray(sources).flatMap(Functions.identity(), true, sources.length);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(@NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      return fromArray(source1, source2).flatMap(Functions.identity(), true, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(
      @NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2, @NonNull Publisher<? extends T> source3
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      return fromArray(source1, source2, source3).flatMap(Functions.identity(), true, 3);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> mergeDelayError(
      @NonNull Publisher<? extends T> source1,
      @NonNull Publisher<? extends T> source2,
      @NonNull Publisher<? extends T> source3,
      @NonNull Publisher<? extends T> source4
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      return fromArray(source1, source2, source3, source4).flatMap(Functions.identity(), true, 4);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> never() {
      return RxJavaPlugins.onAssembly((Flowable<T>)FlowableNever.INSTANCE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static Flowable<Integer> range(int start, int count) {
      if (count < 0) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      } else if (count == 0) {
         return empty();
      } else if (count == 1) {
         return just(start);
      } else if ((long)start + (count - 1) > 2147483647L) {
         throw new IllegalArgumentException("Integer overflow");
      } else {
         return RxJavaPlugins.onAssembly(new FlowableRange(start, count));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static Flowable<Long> rangeLong(long start, long count) {
      if (count < 0L) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      } else if (count == 0L) {
         return empty();
      } else if (count == 1L) {
         return just(start);
      } else {
         long end = start + (count - 1L);
         if (start > 0L && end < 0L) {
            throw new IllegalArgumentException("Overflow! start + count is bigger than Long.MAX_VALUE");
         } else {
            return RxJavaPlugins.onAssembly(new FlowableRangeLong(start, count));
         }
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Single<Boolean> sequenceEqual(@NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2) {
      return sequenceEqual(source1, source2, ObjectHelper.equalsPredicate(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Single<Boolean> sequenceEqual(
      @NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2, @NonNull BiPredicate<? super T, ? super T> isEqual
   ) {
      return sequenceEqual(source1, source2, isEqual, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Single<Boolean> sequenceEqual(
      @NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2, @NonNull BiPredicate<? super T, ? super T> isEqual, int bufferSize
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(isEqual, "isEqual is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableSequenceEqualSingle<>(source1, source2, isEqual, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Single<Boolean> sequenceEqual(@NonNull Publisher<? extends T> source1, @NonNull Publisher<? extends T> source2, int bufferSize) {
      return sequenceEqual(source1, source2, ObjectHelper.equalsPredicate(), bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> switchOnNext(@NonNull Publisher<? extends Publisher<? extends T>> sources, int bufferSize) {
      return fromPublisher(sources).switchMap(Functions.identity(), bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> switchOnNext(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return fromPublisher(sources).switchMap(Functions.identity());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> switchOnNextDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources) {
      return switchOnNextDelayError(sources, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> switchOnNextDelayError(@NonNull Publisher<? extends Publisher<? extends T>> sources, int prefetch) {
      return fromPublisher(sources).switchMapDelayError(Functions.identity(), prefetch);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public static Flowable<Long> timer(long delay, @NonNull TimeUnit unit) {
      return timer(delay, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public static Flowable<Long> timer(long delay, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableTimer(Math.max(0L, delay), unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.NONE)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> unsafeCreate(@NonNull Publisher<T> onSubscribe) {
      Objects.requireNonNull(onSubscribe, "onSubscribe is null");
      if (onSubscribe instanceof Flowable) {
         throw new IllegalArgumentException("unsafeCreate(Flowable) should be upgraded");
      } else {
         return RxJavaPlugins.onAssembly(new FlowableFromPublisher<>(onSubscribe));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T, D> Flowable<T> using(
      @NonNull Supplier<? extends D> resourceSupplier,
      @NonNull Function<? super D, ? extends Publisher<? extends T>> sourceSupplier,
      @NonNull Consumer<? super D> resourceCleanup
   ) {
      return using(resourceSupplier, sourceSupplier, resourceCleanup, true);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public static <T, D> Flowable<T> using(
      @NonNull Supplier<? extends D> resourceSupplier,
      @NonNull Function<? super D, ? extends Publisher<? extends T>> sourceSupplier,
      @NonNull Consumer<? super D> resourceCleanup,
      boolean eager
   ) {
      Objects.requireNonNull(resourceSupplier, "resourceSupplier is null");
      Objects.requireNonNull(sourceSupplier, "sourceSupplier is null");
      Objects.requireNonNull(resourceCleanup, "resourceCleanup is null");
      return RxJavaPlugins.onAssembly(new FlowableUsing<>(resourceSupplier, sourceSupplier, resourceCleanup, eager));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T, R> Flowable<R> zip(@NonNull Iterable<? extends Publisher<? extends T>> sources, @NonNull Function<? super Object[], ? extends R> zipper) {
      Objects.requireNonNull(zipper, "zipper is null");
      Objects.requireNonNull(sources, "sources is null");
      return RxJavaPlugins.onAssembly(new FlowableZip<>(null, sources, zipper, bufferSize(), false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T, R> Flowable<R> zip(
      @NonNull Iterable<? extends Publisher<? extends T>> sources, @NonNull Function<? super Object[], ? extends R> zipper, boolean delayError, int bufferSize
   ) {
      Objects.requireNonNull(zipper, "zipper is null");
      Objects.requireNonNull(sources, "sources is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableZip<>(null, sources, zipper, bufferSize, delayError));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1, @NonNull Publisher<? extends T2> source2, @NonNull BiFunction<? super T1, ? super T2, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull BiFunction<? super T1, ? super T2, ? extends R> zipper,
      boolean delayError
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), delayError, bufferSize(), source1, source2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull BiFunction<? super T1, ? super T2, ? extends R> zipper,
      boolean delayError,
      int bufferSize
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), delayError, bufferSize, source1, source2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Function3<? super T1, ? super T2, ? super T3, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Function4<? super T1, ? super T2, ? super T3, ? super T4, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3, source4);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Function5<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3, source4, source5);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Function6<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3, source4, source5, source6);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, T7, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Publisher<? extends T7> source7,
      @NonNull Function7<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(source7, "source7 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3, source4, source5, source6, source7);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, T7, T8, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Publisher<? extends T7> source7,
      @NonNull Publisher<? extends T8> source8,
      @NonNull Function8<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(source7, "source7 is null");
      Objects.requireNonNull(source8, "source8 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3, source4, source5, source6, source7, source8);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T1, T2, T3, T4, T5, T6, T7, T8, T9, R> Flowable<R> zip(
      @NonNull Publisher<? extends T1> source1,
      @NonNull Publisher<? extends T2> source2,
      @NonNull Publisher<? extends T3> source3,
      @NonNull Publisher<? extends T4> source4,
      @NonNull Publisher<? extends T5> source5,
      @NonNull Publisher<? extends T6> source6,
      @NonNull Publisher<? extends T7> source7,
      @NonNull Publisher<? extends T8> source8,
      @NonNull Publisher<? extends T9> source9,
      @NonNull Function9<? super T1, ? super T2, ? super T3, ? super T4, ? super T5, ? super T6, ? super T7, ? super T8, ? super T9, ? extends R> zipper
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(source5, "source5 is null");
      Objects.requireNonNull(source6, "source6 is null");
      Objects.requireNonNull(source7, "source7 is null");
      Objects.requireNonNull(source8, "source8 is null");
      Objects.requireNonNull(source9, "source9 is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return zipArray(Functions.toFunction(zipper), false, bufferSize(), source1, source2, source3, source4, source5, source6, source7, source8, source9);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public static <T, R> Flowable<R> zipArray(
      @NonNull Function<? super Object[], ? extends R> zipper, boolean delayError, int bufferSize, @NonNull Publisher<? extends T>... sources
   ) {
      Objects.requireNonNull(sources, "sources is null");
      if (sources.length == 0) {
         return empty();
      }

      Objects.requireNonNull(zipper, "zipper is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableZip<>(sources, null, zipper, bufferSize, delayError));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<Boolean> all(@NonNull Predicate<? super T> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableAllSingle<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> ambWith(@NonNull Publisher<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return ambArray(this, other);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<Boolean> any(@NonNull Predicate<? super T> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableAnySingle<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final T blockingFirst() {
      BlockingFirstSubscriber<T> s = new BlockingFirstSubscriber<>();
      this.subscribe(s);
      T v = s.blockingGet();
      if (v != null) {
         return v;
      } else {
         throw new NoSuchElementException();
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final T blockingFirst(@NonNull T defaultItem) {
      Objects.requireNonNull(defaultItem, "defaultItem is null");
      BlockingFirstSubscriber<T> s = new BlockingFirstSubscriber<>();
      this.subscribe(s);
      T v = s.blockingGet();
      return v != null ? v : defaultItem;
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   public final void blockingForEach(@NonNull Consumer<? super T> onNext) {
      this.blockingForEach(onNext, bufferSize());
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   public final void blockingForEach(@NonNull Consumer<? super T> onNext, int bufferSize) {
      Objects.requireNonNull(onNext, "onNext is null");
      Iterator<T> it = this.blockingIterable(bufferSize).iterator();

      while (it.hasNext()) {
         try {
            onNext.accept(it.next());
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            ((Disposable)it).dispose();
            throw ExceptionHelper.wrapOrThrow(e);
         }
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Iterable<T> blockingIterable() {
      return this.blockingIterable(bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Iterable<T> blockingIterable(int bufferSize) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return new BlockingFlowableIterable<>(this, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final T blockingLast() {
      BlockingLastSubscriber<T> s = new BlockingLastSubscriber<>();
      this.subscribe(s);
      T v = s.blockingGet();
      if (v != null) {
         return v;
      } else {
         throw new NoSuchElementException();
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final T blockingLast(@NonNull T defaultItem) {
      Objects.requireNonNull(defaultItem, "defaultItem is null");
      BlockingLastSubscriber<T> s = new BlockingLastSubscriber<>();
      this.subscribe(s);
      T v = s.blockingGet();
      return v != null ? v : defaultItem;
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Iterable<T> blockingLatest() {
      return new BlockingFlowableLatest<>(this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Iterable<T> blockingMostRecent(@NonNull T initialItem) {
      Objects.requireNonNull(initialItem, "initialItem is null");
      return new BlockingFlowableMostRecent<>(this, initialItem);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Iterable<T> blockingNext() {
      return new BlockingFlowableNext<>(this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final T blockingSingle() {
      return this.singleOrError().blockingGet();
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final T blockingSingle(@NonNull T defaultItem) {
      return this.single(defaultItem).blockingGet();
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Future<T> toFuture() {
      return this.subscribeWith(new FutureSubscriber<>());
   }

   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   public final void blockingSubscribe() {
      FlowableBlockingSubscribe.subscribe(this);
   }

   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   public final void blockingSubscribe(@NonNull Consumer<? super T> onNext) {
      FlowableBlockingSubscribe.subscribe(this, onNext, Functions.ON_ERROR_MISSING, Functions.EMPTY_ACTION);
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   public final void blockingSubscribe(@NonNull Consumer<? super T> onNext, int bufferSize) {
      FlowableBlockingSubscribe.subscribe(this, onNext, Functions.ON_ERROR_MISSING, Functions.EMPTY_ACTION, bufferSize);
   }

   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   public final void blockingSubscribe(@NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError) {
      FlowableBlockingSubscribe.subscribe(this, onNext, onError, Functions.EMPTY_ACTION);
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   public final void blockingSubscribe(@NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError, int bufferSize) {
      FlowableBlockingSubscribe.subscribe(this, onNext, onError, Functions.EMPTY_ACTION, bufferSize);
   }

   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   public final void blockingSubscribe(@NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError, @NonNull Action onComplete) {
      FlowableBlockingSubscribe.subscribe(this, onNext, onError, onComplete);
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   public final void blockingSubscribe(
      @NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError, @NonNull Action onComplete, int bufferSize
   ) {
      FlowableBlockingSubscribe.subscribe(this, onNext, onError, onComplete, bufferSize);
   }

   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   public final void blockingSubscribe(@NonNull Subscriber<? super T> subscriber) {
      Objects.requireNonNull(subscriber, "subscriber is null");
      FlowableBlockingSubscribe.subscribe(this, subscriber);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<List<T>> buffer(int count) {
      return this.buffer(count, count);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<List<T>> buffer(int count, int skip) {
      return this.buffer(count, skip, ArrayListSupplier.asSupplier());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U extends Collection<? super T>> Flowable<U> buffer(int count, int skip, @NonNull Supplier<U> bufferSupplier) {
      ObjectHelper.verifyPositive(count, "count");
      ObjectHelper.verifyPositive(skip, "skip");
      Objects.requireNonNull(bufferSupplier, "bufferSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableBuffer<>(this, count, skip, bufferSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U extends Collection<? super T>> Flowable<U> buffer(int count, @NonNull Supplier<U> bufferSupplier) {
      return this.buffer(count, count, bufferSupplier);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<List<T>> buffer(long timespan, long timeskip, @NonNull TimeUnit unit) {
      return this.buffer(timespan, timeskip, unit, Schedulers.computation(), ArrayListSupplier.asSupplier());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<List<T>> buffer(long timespan, long timeskip, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.buffer(timespan, timeskip, unit, scheduler, ArrayListSupplier.asSupplier());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final <U extends Collection<? super T>> Flowable<U> buffer(
      long timespan, long timeskip, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, @NonNull Supplier<U> bufferSupplier
   ) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(bufferSupplier, "bufferSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableBufferTimed<>(this, timespan, timeskip, unit, scheduler, bufferSupplier, Integer.MAX_VALUE, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<List<T>> buffer(long timespan, @NonNull TimeUnit unit) {
      return this.buffer(timespan, unit, Schedulers.computation(), Integer.MAX_VALUE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<List<T>> buffer(long timespan, @NonNull TimeUnit unit, int count) {
      return this.buffer(timespan, unit, Schedulers.computation(), count);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<List<T>> buffer(long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, int count) {
      return this.buffer(timespan, unit, scheduler, count, ArrayListSupplier.asSupplier(), false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final <U extends Collection<? super T>> Flowable<U> buffer(
      long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, int count, @NonNull Supplier<U> bufferSupplier, boolean restartTimerOnMaxSize
   ) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(bufferSupplier, "bufferSupplier is null");
      ObjectHelper.verifyPositive(count, "count");
      return RxJavaPlugins.onAssembly(new FlowableBufferTimed<>(this, timespan, timespan, unit, scheduler, bufferSupplier, count, restartTimerOnMaxSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<List<T>> buffer(long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.buffer(timespan, unit, scheduler, Integer.MAX_VALUE, ArrayListSupplier.asSupplier(), false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <TOpening, TClosing> Flowable<List<T>> buffer(
      @NonNull Publisher<? extends TOpening> openingIndicator, @NonNull Function<? super TOpening, ? extends Publisher<? extends TClosing>> closingIndicator
   ) {
      return this.buffer(openingIndicator, closingIndicator, ArrayListSupplier.asSupplier());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <TOpening, TClosing, U extends Collection<? super T>> Flowable<U> buffer(
      @NonNull Publisher<? extends TOpening> openingIndicator,
      @NonNull Function<? super TOpening, ? extends Publisher<? extends TClosing>> closingIndicator,
      @NonNull Supplier<U> bufferSupplier
   ) {
      Objects.requireNonNull(openingIndicator, "openingIndicator is null");
      Objects.requireNonNull(closingIndicator, "closingIndicator is null");
      Objects.requireNonNull(bufferSupplier, "bufferSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableBufferBoundary<>(this, openingIndicator, closingIndicator, bufferSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <B> Flowable<List<T>> buffer(@NonNull Publisher<B> boundaryIndicator) {
      return this.buffer(boundaryIndicator, ArrayListSupplier.asSupplier());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <B> Flowable<List<T>> buffer(@NonNull Publisher<B> boundaryIndicator, int initialCapacity) {
      ObjectHelper.verifyPositive(initialCapacity, "initialCapacity");
      return this.buffer(boundaryIndicator, Functions.createArrayList(initialCapacity));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <B, U extends Collection<? super T>> Flowable<U> buffer(@NonNull Publisher<B> boundaryIndicator, @NonNull Supplier<U> bufferSupplier) {
      Objects.requireNonNull(boundaryIndicator, "boundaryIndicator is null");
      Objects.requireNonNull(bufferSupplier, "bufferSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableBufferExactBoundary<>(this, boundaryIndicator, bufferSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> cache() {
      return this.cacheWithInitialCapacity(16);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> cacheWithInitialCapacity(int initialCapacity) {
      ObjectHelper.verifyPositive(initialCapacity, "initialCapacity");
      return RxJavaPlugins.onAssembly(new FlowableCache<>(this, initialCapacity));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<U> cast(@NonNull Class<U> clazz) {
      Objects.requireNonNull(clazz, "clazz is null");
      return this.map(Functions.castFunction(clazz));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Single<U> collect(@NonNull Supplier<? extends U> initialItemSupplier, @NonNull BiConsumer<? super U, ? super T> collector) {
      Objects.requireNonNull(initialItemSupplier, "initialItemSupplier is null");
      Objects.requireNonNull(collector, "collector is null");
      return RxJavaPlugins.onAssembly(new FlowableCollectSingle<>(this, initialItemSupplier, collector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Single<U> collectInto(U initialItem, @NonNull BiConsumer<? super U, ? super T> collector) {
      Objects.requireNonNull(initialItem, "initialItem is null");
      return this.collect(Functions.justSupplier(initialItem), collector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> compose(@NonNull FlowableTransformer<? super T, ? extends R> composer) {
      return fromPublisher(Objects.requireNonNull(composer, "composer is null").apply(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper) {
      return this.concatMap(mapper, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      if (this instanceof ScalarSupplier) {
         T v = ((ScalarSupplier)this).get();
         return v == null ? empty() : FlowableScalarXMap.scalarXMap(v, mapper);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableConcatMap<>(this, mapper, prefetch, ErrorMode.IMMEDIATE));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final <R> Flowable<R> concatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, int prefetch, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapScheduler<>(this, mapper, prefetch, ErrorMode.IMMEDIATE, scheduler));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Completable concatMapCompletable(@NonNull Function<? super T, ? extends CompletableSource> mapper) {
      return this.concatMapCompletable(mapper, 2);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Completable concatMapCompletable(@NonNull Function<? super T, ? extends CompletableSource> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapCompletable<>(this, mapper, ErrorMode.IMMEDIATE, prefetch));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Completable concatMapCompletableDelayError(@NonNull Function<? super T, ? extends CompletableSource> mapper) {
      return this.concatMapCompletableDelayError(mapper, true, 2);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Completable concatMapCompletableDelayError(@NonNull Function<? super T, ? extends CompletableSource> mapper, boolean tillTheEnd) {
      return this.concatMapCompletableDelayError(mapper, tillTheEnd, 2);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Completable concatMapCompletableDelayError(@NonNull Function<? super T, ? extends CompletableSource> mapper, boolean tillTheEnd, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapCompletable<>(this, mapper, tillTheEnd ? ErrorMode.END : ErrorMode.BOUNDARY, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapDelayError(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper) {
      return this.concatMapDelayError(mapper, true, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapDelayError(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean tillTheEnd, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      if (this instanceof ScalarSupplier) {
         T v = ((ScalarSupplier)this).get();
         return v == null ? empty() : FlowableScalarXMap.scalarXMap(v, mapper);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableConcatMap<>(this, mapper, prefetch, tillTheEnd ? ErrorMode.END : ErrorMode.BOUNDARY));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final <R> Flowable<R> concatMapDelayError(
      @NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean tillTheEnd, int prefetch, @NonNull Scheduler scheduler
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapScheduler<>(this, mapper, prefetch, tillTheEnd ? ErrorMode.END : ErrorMode.BOUNDARY, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapEager(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper) {
      return this.concatMapEager(mapper, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapEager(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, int maxConcurrency, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapEager<>(this, mapper, maxConcurrency, prefetch, ErrorMode.IMMEDIATE));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapEagerDelayError(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean tillTheEnd) {
      return this.concatMapEagerDelayError(mapper, tillTheEnd, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapEagerDelayError(
      @NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean tillTheEnd, int maxConcurrency, int prefetch
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapEager<>(this, mapper, maxConcurrency, prefetch, tillTheEnd ? ErrorMode.END : ErrorMode.BOUNDARY));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<U> concatMapIterable(@NonNull Function<? super T, ? extends Iterable<? extends U>> mapper) {
      return this.concatMapIterable(mapper, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<U> concatMapIterable(@NonNull Function<? super T, ? extends Iterable<? extends U>> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableFlattenIterable<>(this, mapper, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapMaybe(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      return this.concatMapMaybe(mapper, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapMaybe(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapMaybe<>(this, mapper, ErrorMode.IMMEDIATE, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapMaybeDelayError(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      return this.concatMapMaybeDelayError(mapper, true, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapMaybeDelayError(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean tillTheEnd) {
      return this.concatMapMaybeDelayError(mapper, tillTheEnd, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapMaybeDelayError(
      @NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean tillTheEnd, int prefetch
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapMaybe<>(this, mapper, tillTheEnd ? ErrorMode.END : ErrorMode.BOUNDARY, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapSingle(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper) {
      return this.concatMapSingle(mapper, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapSingle(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapSingle<>(this, mapper, ErrorMode.IMMEDIATE, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapSingleDelayError(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper) {
      return this.concatMapSingleDelayError(mapper, true, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapSingleDelayError(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean tillTheEnd) {
      return this.concatMapSingleDelayError(mapper, tillTheEnd, 2);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapSingleDelayError(
      @NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean tillTheEnd, int prefetch
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableConcatMapSingle<>(this, mapper, tillTheEnd ? ErrorMode.END : ErrorMode.BOUNDARY, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> concatWith(@NonNull Publisher<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return concat(this, other);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> concatWith(@NonNull SingleSource<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableConcatWithSingle<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> concatWith(@NonNull MaybeSource<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableConcatWithMaybe<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> concatWith(@NonNull CompletableSource other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableConcatWithCompletable<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<Boolean> contains(@NonNull Object item) {
      Objects.requireNonNull(item, "item is null");
      return this.any(Functions.equalsWith((T)item));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<Long> count() {
      return RxJavaPlugins.onAssembly(new FlowableCountSingle<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> debounce(@NonNull Function<? super T, ? extends Publisher<U>> debounceIndicator) {
      Objects.requireNonNull(debounceIndicator, "debounceIndicator is null");
      return RxJavaPlugins.onAssembly(new FlowableDebounce<>(this, debounceIndicator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> debounce(long timeout, @NonNull TimeUnit unit) {
      return this.debounce(timeout, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> debounce(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableDebounceTimed<>(this, timeout, unit, scheduler, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   @Experimental
   public final Flowable<T> debounce(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, @NonNull Consumer<? super T> onDropped) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(onDropped, "onDropped is null");
      return RxJavaPlugins.onAssembly(new FlowableDebounceTimed<>(this, timeout, unit, scheduler, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> defaultIfEmpty(@NonNull T defaultItem) {
      Objects.requireNonNull(defaultItem, "defaultItem is null");
      return this.switchIfEmpty(just(defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> delay(@NonNull Function<? super T, ? extends Publisher<U>> itemDelayIndicator) {
      Objects.requireNonNull(itemDelayIndicator, "itemDelayIndicator is null");
      return this.flatMap(FlowableInternalHelper.itemDelay(itemDelayIndicator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> delay(long time, @NonNull TimeUnit unit) {
      return this.delay(time, unit, Schedulers.computation(), false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> delay(long time, @NonNull TimeUnit unit, boolean delayError) {
      return this.delay(time, unit, Schedulers.computation(), delayError);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> delay(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.delay(time, unit, scheduler, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> delay(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean delayError) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableDelay<>(this, Math.max(0L, time), unit, scheduler, delayError));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<T> delay(@NonNull Publisher<U> subscriptionIndicator, @NonNull Function<? super T, ? extends Publisher<V>> itemDelayIndicator) {
      return this.delaySubscription(subscriptionIndicator).delay(itemDelayIndicator);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> delaySubscription(@NonNull Publisher<U> subscriptionIndicator) {
      Objects.requireNonNull(subscriptionIndicator, "subscriptionIndicator is null");
      return RxJavaPlugins.onAssembly(new FlowableDelaySubscriptionOther<>(this, subscriptionIndicator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> delaySubscription(long time, @NonNull TimeUnit unit) {
      return this.delaySubscription(time, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> delaySubscription(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.delaySubscription(timer(time, unit, scheduler));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final <R> Flowable<R> dematerialize(@NonNull Function<? super T, Notification<R>> selector) {
      Objects.requireNonNull(selector, "selector is null");
      return RxJavaPlugins.onAssembly(new FlowableDematerialize<>(this, selector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> distinct() {
      return this.distinct(Functions.identity(), Functions.createHashSet());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Flowable<T> distinct(@NonNull Function<? super T, K> keySelector) {
      return this.distinct(keySelector, Functions.createHashSet());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Flowable<T> distinct(@NonNull Function<? super T, K> keySelector, @NonNull Supplier<? extends Collection<? super K>> collectionSupplier) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      Objects.requireNonNull(collectionSupplier, "collectionSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableDistinct<>(this, keySelector, collectionSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> distinctUntilChanged() {
      return this.distinctUntilChanged(Functions.identity());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Flowable<T> distinctUntilChanged(@NonNull Function<? super T, K> keySelector) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      return RxJavaPlugins.onAssembly(new FlowableDistinctUntilChanged<>(this, keySelector, ObjectHelper.equalsPredicate()));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> distinctUntilChanged(@NonNull BiPredicate<? super T, ? super T> comparer) {
      Objects.requireNonNull(comparer, "comparer is null");
      return RxJavaPlugins.onAssembly(new FlowableDistinctUntilChanged<>(this, Functions.identity(), comparer));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doFinally(@NonNull Action onFinally) {
      Objects.requireNonNull(onFinally, "onFinally is null");
      return RxJavaPlugins.onAssembly(new FlowableDoFinally<>(this, onFinally));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doAfterNext(@NonNull Consumer<? super T> onAfterNext) {
      Objects.requireNonNull(onAfterNext, "onAfterNext is null");
      return RxJavaPlugins.onAssembly(new FlowableDoAfterNext<>(this, onAfterNext));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doAfterTerminate(@NonNull Action onAfterTerminate) {
      return this.doOnEach(Functions.emptyConsumer(), Functions.emptyConsumer(), Functions.EMPTY_ACTION, onAfterTerminate);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnCancel(@NonNull Action onCancel) {
      return this.doOnLifecycle(Functions.emptyConsumer(), Functions.EMPTY_LONG_CONSUMER, onCancel);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnComplete(@NonNull Action onComplete) {
      return this.doOnEach(Functions.emptyConsumer(), Functions.emptyConsumer(), onComplete, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   private Flowable<T> doOnEach(@NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError, Action onComplete, Action onAfterTerminate) {
      Objects.requireNonNull(onNext, "onNext is null");
      Objects.requireNonNull(onError, "onError is null");
      Objects.requireNonNull(onComplete, "onComplete is null");
      Objects.requireNonNull(onAfterTerminate, "onAfterTerminate is null");
      return RxJavaPlugins.onAssembly(new FlowableDoOnEach<>(this, onNext, onError, onComplete, onAfterTerminate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnEach(@NonNull Consumer<? super Notification<T>> onNotification) {
      Objects.requireNonNull(onNotification, "onNotification is null");
      return this.doOnEach(
         Functions.notificationOnNext(onNotification),
         Functions.notificationOnError(onNotification),
         Functions.notificationOnComplete(onNotification),
         Functions.EMPTY_ACTION
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnEach(@NonNull Subscriber<? super T> subscriber) {
      Objects.requireNonNull(subscriber, "subscriber is null");
      return this.doOnEach(
         FlowableInternalHelper.subscriberOnNext(subscriber),
         FlowableInternalHelper.subscriberOnError((Subscriber<T>)subscriber),
         FlowableInternalHelper.subscriberOnComplete((Subscriber<T>)subscriber),
         Functions.EMPTY_ACTION
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnError(@NonNull Consumer<? super Throwable> onError) {
      return this.doOnEach(Functions.emptyConsumer(), onError, Functions.EMPTY_ACTION, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnLifecycle(@NonNull Consumer<? super Subscription> onSubscribe, @NonNull LongConsumer onRequest, @NonNull Action onCancel) {
      Objects.requireNonNull(onSubscribe, "onSubscribe is null");
      Objects.requireNonNull(onRequest, "onRequest is null");
      Objects.requireNonNull(onCancel, "onCancel is null");
      return RxJavaPlugins.onAssembly(new FlowableDoOnLifecycle<>(this, onSubscribe, onRequest, onCancel));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnNext(@NonNull Consumer<? super T> onNext) {
      return this.doOnEach(onNext, Functions.emptyConsumer(), Functions.EMPTY_ACTION, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnRequest(@NonNull LongConsumer onRequest) {
      return this.doOnLifecycle(Functions.emptyConsumer(), onRequest, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnSubscribe(@NonNull Consumer<? super Subscription> onSubscribe) {
      return this.doOnLifecycle(onSubscribe, Functions.EMPTY_LONG_CONSUMER, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> doOnTerminate(@NonNull Action onTerminate) {
      return this.doOnEach(Functions.emptyConsumer(), Functions.actionConsumer(onTerminate), onTerminate, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Maybe<T> elementAt(long index) {
      if (index < 0L) {
         throw new IndexOutOfBoundsException("index >= 0 required but it was " + index);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableElementAtMaybe<>(this, index));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> elementAt(long index, @NonNull T defaultItem) {
      if (index < 0L) {
         throw new IndexOutOfBoundsException("index >= 0 required but it was " + index);
      }

      Objects.requireNonNull(defaultItem, "defaultItem is null");
      return RxJavaPlugins.onAssembly(new FlowableElementAtSingle<>(this, index, defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> elementAtOrError(long index) {
      if (index < 0L) {
         throw new IndexOutOfBoundsException("index >= 0 required but it was " + index);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableElementAtSingle<>(this, index, null));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> filter(@NonNull Predicate<? super T> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableFilter<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Maybe<T> firstElement() {
      return this.elementAt(0L);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> first(@NonNull T defaultItem) {
      return this.elementAt(0L, defaultItem);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> firstOrError() {
      return this.elementAtOrError(0L);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper) {
      return this.flatMap(mapper, false, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean delayErrors) {
      return this.flatMap(mapper, delayErrors, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, int maxConcurrency) {
      return this.flatMap(mapper, false, maxConcurrency, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean delayErrors, int maxConcurrency) {
      return this.flatMap(mapper, delayErrors, maxConcurrency, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, boolean delayErrors, int maxConcurrency, int bufferSize
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      if (this instanceof ScalarSupplier) {
         T v = ((ScalarSupplier)this).get();
         return v == null ? empty() : FlowableScalarXMap.scalarXMap(v, mapper);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableFlatMap<>(this, mapper, delayErrors, maxConcurrency, bufferSize));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends R>> onNextMapper,
      @NonNull Function<? super Throwable, ? extends Publisher<? extends R>> onErrorMapper,
      @NonNull Supplier<? extends Publisher<? extends R>> onCompleteSupplier
   ) {
      Objects.requireNonNull(onNextMapper, "onNextMapper is null");
      Objects.requireNonNull(onErrorMapper, "onErrorMapper is null");
      Objects.requireNonNull(onCompleteSupplier, "onCompleteSupplier is null");
      return merge(new FlowableMapNotification<>(this, onNextMapper, onErrorMapper, onCompleteSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends R>> onNextMapper,
      @NonNull Function<Throwable, ? extends Publisher<? extends R>> onErrorMapper,
      @NonNull Supplier<? extends Publisher<? extends R>> onCompleteSupplier,
      int maxConcurrency
   ) {
      Objects.requireNonNull(onNextMapper, "onNextMapper is null");
      Objects.requireNonNull(onErrorMapper, "onErrorMapper is null");
      Objects.requireNonNull(onCompleteSupplier, "onCompleteSupplier is null");
      return merge(new FlowableMapNotification<>(this, onNextMapper, onErrorMapper, onCompleteSupplier), maxConcurrency);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends U>> mapper, @NonNull BiFunction<? super T, ? super U, ? extends R> combiner
   ) {
      return this.flatMap(mapper, combiner, false, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends U>> mapper,
      @NonNull BiFunction<? super T, ? super U, ? extends R> combiner,
      boolean delayErrors
   ) {
      return this.flatMap(mapper, combiner, delayErrors, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends U>> mapper,
      @NonNull BiFunction<? super T, ? super U, ? extends R> combiner,
      boolean delayErrors,
      int maxConcurrency
   ) {
      return this.flatMap(mapper, combiner, delayErrors, maxConcurrency, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends U>> mapper,
      @NonNull BiFunction<? super T, ? super U, ? extends R> combiner,
      boolean delayErrors,
      int maxConcurrency,
      int bufferSize
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      Objects.requireNonNull(combiner, "combiner is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return this.flatMap(FlowableInternalHelper.flatMapWithCombiner(mapper, combiner), delayErrors, maxConcurrency, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> flatMap(
      @NonNull Function<? super T, ? extends Publisher<? extends U>> mapper,
      @NonNull BiFunction<? super T, ? super U, ? extends R> combiner,
      int maxConcurrency
   ) {
      return this.flatMap(mapper, combiner, false, maxConcurrency, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Completable flatMapCompletable(@NonNull Function<? super T, ? extends CompletableSource> mapper) {
      return this.flatMapCompletable(mapper, false, Integer.MAX_VALUE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Completable flatMapCompletable(@NonNull Function<? super T, ? extends CompletableSource> mapper, boolean delayErrors, int maxConcurrency) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      return RxJavaPlugins.onAssembly(new FlowableFlatMapCompletableCompletable<>(this, mapper, delayErrors, maxConcurrency));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<U> flatMapIterable(@NonNull Function<? super T, ? extends Iterable<? extends U>> mapper) {
      return this.flatMapIterable(mapper, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<U> flatMapIterable(@NonNull Function<? super T, ? extends Iterable<? extends U>> mapper, int bufferSize) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableFlattenIterable<>(this, mapper, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<V> flatMapIterable(
      @NonNull Function<? super T, ? extends Iterable<? extends U>> mapper, @NonNull BiFunction<? super T, ? super U, ? extends V> combiner
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return this.flatMap(FlowableInternalHelper.flatMapIntoIterable(mapper), combiner, false, bufferSize(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<V> flatMapIterable(
      @NonNull Function<? super T, ? extends Iterable<? extends U>> mapper, @NonNull BiFunction<? super T, ? super U, ? extends V> combiner, int prefetch
   ) {
      Objects.requireNonNull(mapper, "mapper is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return this.flatMap(FlowableInternalHelper.flatMapIntoIterable(mapper), combiner, false, bufferSize(), prefetch);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMapMaybe(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      return this.flatMapMaybe(mapper, false, Integer.MAX_VALUE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMapMaybe(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper, boolean delayErrors, int maxConcurrency) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      return RxJavaPlugins.onAssembly(new FlowableFlatMapMaybe<>(this, mapper, delayErrors, maxConcurrency));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMapSingle(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper) {
      return this.flatMapSingle(mapper, false, Integer.MAX_VALUE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMapSingle(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean delayErrors, int maxConcurrency) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(maxConcurrency, "maxConcurrency");
      return RxJavaPlugins.onAssembly(new FlowableFlatMapSingle<>(this, mapper, delayErrors, maxConcurrency));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.NONE)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable forEach(@NonNull Consumer<? super T> onNext) {
      return this.subscribe(onNext);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.NONE)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable forEachWhile(@NonNull Predicate<? super T> onNext) {
      return this.forEachWhile(onNext, Functions.ON_ERROR_MISSING, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.NONE)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable forEachWhile(@NonNull Predicate<? super T> onNext, @NonNull Consumer<? super Throwable> onError) {
      return this.forEachWhile(onNext, onError, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.NONE)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable forEachWhile(@NonNull Predicate<? super T> onNext, @NonNull Consumer<? super Throwable> onError, @NonNull Action onComplete) {
      Objects.requireNonNull(onNext, "onNext is null");
      Objects.requireNonNull(onError, "onError is null");
      Objects.requireNonNull(onComplete, "onComplete is null");
      ForEachWhileSubscriber<T> s = new ForEachWhileSubscriber<>(onNext, onError, onComplete);
      this.subscribe(s);
      return s;
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Flowable<GroupedFlowable<K, T>> groupBy(@NonNull Function<? super T, ? extends K> keySelector) {
      return this.groupBy(keySelector, Functions.identity(), false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Flowable<GroupedFlowable<K, T>> groupBy(@NonNull Function<? super T, ? extends K> keySelector, boolean delayError) {
      return this.groupBy(keySelector, Functions.identity(), delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Flowable<GroupedFlowable<K, V>> groupBy(
      @NonNull Function<? super T, ? extends K> keySelector, @NonNull Function<? super T, ? extends V> valueSelector
   ) {
      return this.groupBy(keySelector, valueSelector, false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Flowable<GroupedFlowable<K, V>> groupBy(
      @NonNull Function<? super T, ? extends K> keySelector, @NonNull Function<? super T, ? extends V> valueSelector, boolean delayError
   ) {
      return this.groupBy(keySelector, valueSelector, delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Flowable<GroupedFlowable<K, V>> groupBy(
      @NonNull Function<? super T, ? extends K> keySelector, @NonNull Function<? super T, ? extends V> valueSelector, boolean delayError, int bufferSize
   ) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      Objects.requireNonNull(valueSelector, "valueSelector is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableGroupBy<>(this, keySelector, valueSelector, bufferSize, delayError, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Flowable<GroupedFlowable<K, V>> groupBy(
      @NonNull Function<? super T, ? extends K> keySelector,
      @NonNull Function<? super T, ? extends V> valueSelector,
      boolean delayError,
      int bufferSize,
      @NonNull Function<? super Consumer<Object>, ? extends Map<K, Object>> evictingMapFactory
   ) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      Objects.requireNonNull(valueSelector, "valueSelector is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      Objects.requireNonNull(evictingMapFactory, "evictingMapFactory is null");
      return RxJavaPlugins.onAssembly(new FlowableGroupBy<>(this, keySelector, valueSelector, bufferSize, delayError, evictingMapFactory));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <TRight, TLeftEnd, TRightEnd, R> Flowable<R> groupJoin(
      @NonNull Publisher<? extends TRight> other,
      @NonNull Function<? super T, ? extends Publisher<TLeftEnd>> leftEnd,
      @NonNull Function<? super TRight, ? extends Publisher<TRightEnd>> rightEnd,
      @NonNull BiFunction<? super T, ? super Flowable<TRight>, ? extends R> resultSelector
   ) {
      Objects.requireNonNull(other, "other is null");
      Objects.requireNonNull(leftEnd, "leftEnd is null");
      Objects.requireNonNull(rightEnd, "rightEnd is null");
      Objects.requireNonNull(resultSelector, "resultSelector is null");
      return RxJavaPlugins.onAssembly(new FlowableGroupJoin<>(this, other, leftEnd, rightEnd, resultSelector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> hide() {
      return RxJavaPlugins.onAssembly(new FlowableHide<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Completable ignoreElements() {
      return RxJavaPlugins.onAssembly(new FlowableIgnoreElementsCompletable<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<Boolean> isEmpty() {
      return this.all(Functions.alwaysFalse());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <TRight, TLeftEnd, TRightEnd, R> Flowable<R> join(
      @NonNull Publisher<? extends TRight> other,
      @NonNull Function<? super T, ? extends Publisher<TLeftEnd>> leftEnd,
      @NonNull Function<? super TRight, ? extends Publisher<TRightEnd>> rightEnd,
      @NonNull BiFunction<? super T, ? super TRight, ? extends R> resultSelector
   ) {
      Objects.requireNonNull(other, "other is null");
      Objects.requireNonNull(leftEnd, "leftEnd is null");
      Objects.requireNonNull(rightEnd, "rightEnd is null");
      Objects.requireNonNull(resultSelector, "resultSelector is null");
      return RxJavaPlugins.onAssembly(new FlowableJoin<>(this, other, leftEnd, rightEnd, resultSelector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Maybe<T> lastElement() {
      return RxJavaPlugins.onAssembly(new FlowableLastMaybe<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> last(@NonNull T defaultItem) {
      Objects.requireNonNull(defaultItem, "defaultItem is null");
      return RxJavaPlugins.onAssembly(new FlowableLastSingle<>(this, defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> lastOrError() {
      return RxJavaPlugins.onAssembly(new FlowableLastSingle<>(this, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> lift(@NonNull FlowableOperator<? extends R, ? super T> lifter) {
      Objects.requireNonNull(lifter, "lifter is null");
      return RxJavaPlugins.onAssembly(new FlowableLift<>(this, lifter));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> map(@NonNull Function<? super T, ? extends R> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableMap<>(this, mapper));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Notification<T>> materialize() {
      return RxJavaPlugins.onAssembly(new FlowableMaterialize<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> mergeWith(@NonNull Publisher<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return merge(this, other);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> mergeWith(@NonNull SingleSource<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableMergeWithSingle<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> mergeWith(@NonNull MaybeSource<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableMergeWithMaybe<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> mergeWith(@NonNull CompletableSource other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableMergeWithCompletable<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> observeOn(@NonNull Scheduler scheduler) {
      return this.observeOn(scheduler, false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> observeOn(@NonNull Scheduler scheduler, boolean delayError) {
      return this.observeOn(scheduler, delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> observeOn(@NonNull Scheduler scheduler, boolean delayError, int bufferSize) {
      Objects.requireNonNull(scheduler, "scheduler is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableObserveOn<>(this, scheduler, delayError, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<U> ofType(@NonNull Class<U> clazz) {
      Objects.requireNonNull(clazz, "clazz is null");
      return this.filter(Functions.isInstanceOf(clazz)).cast(clazz);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer() {
      return this.onBackpressureBuffer(bufferSize(), false, true);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(boolean delayError) {
      return this.onBackpressureBuffer(bufferSize(), delayError, true);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(int capacity) {
      return this.onBackpressureBuffer(capacity, false, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(int capacity, boolean delayError) {
      return this.onBackpressureBuffer(capacity, delayError, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(int capacity, boolean delayError, boolean unbounded) {
      ObjectHelper.verifyPositive(capacity, "capacity");
      return RxJavaPlugins.onAssembly(
         new FlowableOnBackpressureBuffer<>(this, capacity, unbounded, delayError, Functions.EMPTY_ACTION, Functions.emptyConsumer())
      );
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(int capacity, boolean delayError, boolean unbounded, @NonNull Action onOverflow) {
      Objects.requireNonNull(onOverflow, "onOverflow is null");
      ObjectHelper.verifyPositive(capacity, "capacity");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureBuffer<>(this, capacity, unbounded, delayError, onOverflow, Functions.emptyConsumer()));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   @Experimental
   public final Flowable<T> onBackpressureBuffer(
      int capacity, boolean delayError, boolean unbounded, @NonNull Action onOverflow, @NonNull Consumer<? super T> onDropped
   ) {
      Objects.requireNonNull(onOverflow, "onOverflow is null");
      Objects.requireNonNull(onDropped, "onDropped is null");
      ObjectHelper.verifyPositive(capacity, "capacity");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureBuffer<>(this, capacity, unbounded, delayError, onOverflow, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(int capacity, @NonNull Action onOverflow) {
      return this.onBackpressureBuffer(capacity, false, false, onOverflow);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureBuffer(long capacity, @Nullable Action onOverflow, @NonNull BackpressureOverflowStrategy overflowStrategy) {
      Objects.requireNonNull(overflowStrategy, "overflowStrategy is null");
      ObjectHelper.verifyPositive(capacity, "capacity");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureBufferStrategy<>(this, capacity, onOverflow, overflowStrategy, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   @Experimental
   public final Flowable<T> onBackpressureBuffer(
      long capacity, @Nullable Action onOverflow, @NonNull BackpressureOverflowStrategy overflowStrategy, @NonNull Consumer<? super T> onDropped
   ) {
      Objects.requireNonNull(overflowStrategy, "overflowStrategy is null");
      Objects.requireNonNull(onDropped, "onDropped is null");
      ObjectHelper.verifyPositive(capacity, "capacity");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureBufferStrategy<>(this, capacity, onOverflow, overflowStrategy, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureDrop() {
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureDrop<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureDrop(@NonNull Consumer<? super T> onDrop) {
      Objects.requireNonNull(onDrop, "onDrop is null");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureDrop<>(this, onDrop));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureLatest() {
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureLatest<>(this, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   @Experimental
   public final Flowable<T> onBackpressureLatest(@NonNull Consumer<? super T> onDropped) {
      Objects.requireNonNull(onDropped, "onDropped is null");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureLatest<>(this, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onBackpressureReduce(@NonNull BiFunction<T, T, T> reducer) {
      Objects.requireNonNull(reducer, "reducer is null");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureReduce<>(this, reducer));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> onBackpressureReduce(@NonNull Supplier<R> supplier, @NonNull BiFunction<R, ? super T, R> reducer) {
      Objects.requireNonNull(supplier, "supplier is null");
      Objects.requireNonNull(reducer, "reducer is null");
      return RxJavaPlugins.onAssembly(new FlowableOnBackpressureReduceWith<>(this, supplier, reducer));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final Flowable<T> onErrorComplete() {
      return this.onErrorComplete(Functions.alwaysTrue());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onErrorComplete(@NonNull Predicate<? super Throwable> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableOnErrorComplete<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onErrorResumeNext(@NonNull Function<? super Throwable, ? extends Publisher<? extends T>> fallbackSupplier) {
      Objects.requireNonNull(fallbackSupplier, "fallbackSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableOnErrorNext<>(this, fallbackSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onErrorResumeWith(@NonNull Publisher<? extends T> fallback) {
      Objects.requireNonNull(fallback, "fallback is null");
      return this.onErrorResumeNext(Functions.justFunction(fallback));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onErrorReturn(@NonNull Function<? super Throwable, ? extends T> itemSupplier) {
      Objects.requireNonNull(itemSupplier, "itemSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableOnErrorReturn<>(this, itemSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onErrorReturnItem(@NonNull T item) {
      Objects.requireNonNull(item, "item is null");
      return this.onErrorReturn(Functions.justFunction(item));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> onTerminateDetach() {
      return RxJavaPlugins.onAssembly(new FlowableDetach<>(this));
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @CheckReturnValue
   @NonNull
   public final ParallelFlowable<T> parallel() {
      return ParallelFlowable.from(this);
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @CheckReturnValue
   @NonNull
   public final ParallelFlowable<T> parallel(int parallelism) {
      return ParallelFlowable.from(this, parallelism);
   }

   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @CheckReturnValue
   @NonNull
   public final ParallelFlowable<T> parallel(int parallelism, int prefetch) {
      return ParallelFlowable.from(this, parallelism, prefetch);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final ConnectableFlowable<T> publish() {
      return this.publish(bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> publish(@NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector) {
      return this.publish(selector, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> publish(@NonNull Function<? super Flowable<T>, ? extends Publisher<? extends R>> selector, int prefetch) {
      Objects.requireNonNull(selector, "selector is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowablePublishMulticast<>(this, selector, prefetch, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final ConnectableFlowable<T> publish(int bufferSize) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowablePublish<>(this, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> rebatchRequests(int n) {
      return this.observeOn(ImmediateThinScheduler.INSTANCE, true, n);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Maybe<T> reduce(@NonNull BiFunction<T, T, T> reducer) {
      Objects.requireNonNull(reducer, "reducer is null");
      return RxJavaPlugins.onAssembly(new FlowableReduceMaybe<>(this, reducer));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Single<R> reduce(R seed, @NonNull BiFunction<R, ? super T, R> reducer) {
      Objects.requireNonNull(seed, "seed is null");
      Objects.requireNonNull(reducer, "reducer is null");
      return RxJavaPlugins.onAssembly(new FlowableReduceSeedSingle<>(this, seed, reducer));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Single<R> reduceWith(@NonNull Supplier<R> seedSupplier, @NonNull BiFunction<R, ? super T, R> reducer) {
      Objects.requireNonNull(seedSupplier, "seedSupplier is null");
      Objects.requireNonNull(reducer, "reducer is null");
      return RxJavaPlugins.onAssembly(new FlowableReduceWithSingle<>(this, seedSupplier, reducer));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> repeat() {
      return this.repeat(Long.MAX_VALUE);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> repeat(long times) {
      if (times < 0L) {
         throw new IllegalArgumentException("times >= 0 required but it was " + times);
      } else {
         return times == 0L ? empty() : RxJavaPlugins.onAssembly(new FlowableRepeat<>(this, times));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> repeatUntil(@NonNull BooleanSupplier stop) {
      Objects.requireNonNull(stop, "stop is null");
      return RxJavaPlugins.onAssembly(new FlowableRepeatUntil<>(this, stop));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> repeatWhen(@NonNull Function<? super Flowable<Object>, ? extends Publisher<?>> handler) {
      Objects.requireNonNull(handler, "handler is null");
      return RxJavaPlugins.onAssembly(new FlowableRepeatWhen<>(this, handler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final ConnectableFlowable<T> replay() {
      return FlowableReplay.createFrom(this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> replay(@NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector) {
      Objects.requireNonNull(selector, "selector is null");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> replay(@NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector, int bufferSize) {
      Objects.requireNonNull(selector, "selector is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this, bufferSize, false), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> replay(@NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector, int bufferSize, boolean eagerTruncate) {
      Objects.requireNonNull(selector, "selector is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this, bufferSize, eagerTruncate), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final <R> Flowable<R> replay(
      @NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector, int bufferSize, long time, @NonNull TimeUnit unit
   ) {
      return this.replay(selector, bufferSize, time, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final <R> Flowable<R> replay(
      @NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector, int bufferSize, long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler
   ) {
      Objects.requireNonNull(selector, "selector is null");
      Objects.requireNonNull(unit, "unit is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this, bufferSize, time, unit, scheduler, false), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final <R> Flowable<R> replay(
      @NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector,
      int bufferSize,
      long time,
      @NonNull TimeUnit unit,
      @NonNull Scheduler scheduler,
      boolean eagerTruncate
   ) {
      Objects.requireNonNull(selector, "selector is null");
      Objects.requireNonNull(unit, "unit is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this, bufferSize, time, unit, scheduler, eagerTruncate), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final <R> Flowable<R> replay(@NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector, long time, @NonNull TimeUnit unit) {
      return this.replay(selector, time, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final <R> Flowable<R> replay(
      @NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector, long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler
   ) {
      Objects.requireNonNull(selector, "selector is null");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this, time, unit, scheduler, false), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final <R> Flowable<R> replay(
      @NonNull Function<? super Flowable<T>, ? extends Publisher<R>> selector,
      long time,
      @NonNull TimeUnit unit,
      @NonNull Scheduler scheduler,
      boolean eagerTruncate
   ) {
      Objects.requireNonNull(selector, "selector is null");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return FlowableReplay.multicastSelector(FlowableInternalHelper.replaySupplier(this, time, unit, scheduler, eagerTruncate), selector);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final ConnectableFlowable<T> replay(int bufferSize) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return FlowableReplay.create(this, bufferSize, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final ConnectableFlowable<T> replay(int bufferSize, boolean eagerTruncate) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return FlowableReplay.create(this, bufferSize, eagerTruncate);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final ConnectableFlowable<T> replay(int bufferSize, long time, @NonNull TimeUnit unit) {
      return this.replay(bufferSize, time, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final ConnectableFlowable<T> replay(int bufferSize, long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return FlowableReplay.create(this, time, unit, scheduler, bufferSize, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final ConnectableFlowable<T> replay(int bufferSize, long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean eagerTruncate) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return FlowableReplay.create(this, time, unit, scheduler, bufferSize, eagerTruncate);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final ConnectableFlowable<T> replay(long time, @NonNull TimeUnit unit) {
      return this.replay(time, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final ConnectableFlowable<T> replay(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return FlowableReplay.create(this, time, unit, scheduler, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final ConnectableFlowable<T> replay(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean eagerTruncate) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return FlowableReplay.create(this, time, unit, scheduler, eagerTruncate);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retry() {
      return this.retry(Long.MAX_VALUE, Functions.alwaysTrue());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retry(@NonNull BiPredicate<? super Integer, ? super Throwable> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableRetryBiPredicate<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retry(long times) {
      return this.retry(times, Functions.alwaysTrue());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retry(long times, @NonNull Predicate<? super Throwable> predicate) {
      if (times < 0L) {
         throw new IllegalArgumentException("times >= 0 required but it was " + times);
      }

      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableRetryPredicate<>(this, times, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retry(@NonNull Predicate<? super Throwable> predicate) {
      return this.retry(Long.MAX_VALUE, predicate);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retryUntil(@NonNull BooleanSupplier stop) {
      Objects.requireNonNull(stop, "stop is null");
      return this.retry(Long.MAX_VALUE, Functions.predicateReverseFor(stop));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> retryWhen(@NonNull Function<? super Flowable<Throwable>, ? extends Publisher<?>> handler) {
      Objects.requireNonNull(handler, "handler is null");
      return RxJavaPlugins.onAssembly(new FlowableRetryWhen<>(this, handler));
   }

   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   public final void safeSubscribe(@NonNull Subscriber<? super T> subscriber) {
      Objects.requireNonNull(subscriber, "subscriber is null");
      if (subscriber instanceof SafeSubscriber) {
         this.subscribe((SafeSubscriber)subscriber);
      } else {
         this.subscribe(new SafeSubscriber<>(subscriber));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> sample(long period, @NonNull TimeUnit unit) {
      return this.sample(period, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> sample(long period, @NonNull TimeUnit unit, boolean emitLast) {
      return this.sample(period, unit, Schedulers.computation(), emitLast);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> sample(long period, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableSampleTimed<>(this, period, unit, scheduler, false, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> sample(long period, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean emitLast) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableSampleTimed<>(this, period, unit, scheduler, emitLast, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   @Experimental
   public final Flowable<T> sample(long period, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean emitLast, @NonNull Consumer<? super T> onDropped) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(onDropped, "onDropped is null");
      return RxJavaPlugins.onAssembly(new FlowableSampleTimed<>(this, period, unit, scheduler, emitLast, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> sample(@NonNull Publisher<U> sampler) {
      Objects.requireNonNull(sampler, "sampler is null");
      return RxJavaPlugins.onAssembly(new FlowableSamplePublisher<>(this, sampler, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> sample(@NonNull Publisher<U> sampler, boolean emitLast) {
      Objects.requireNonNull(sampler, "sampler is null");
      return RxJavaPlugins.onAssembly(new FlowableSamplePublisher<>(this, sampler, emitLast));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> scan(@NonNull BiFunction<T, T, T> accumulator) {
      Objects.requireNonNull(accumulator, "accumulator is null");
      return RxJavaPlugins.onAssembly(new FlowableScan<>(this, accumulator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> scan(R initialValue, @NonNull BiFunction<R, ? super T, R> accumulator) {
      Objects.requireNonNull(initialValue, "initialValue is null");
      return this.scanWith(Functions.justSupplier(initialValue), accumulator);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> scanWith(@NonNull Supplier<R> seedSupplier, @NonNull BiFunction<R, ? super T, R> accumulator) {
      Objects.requireNonNull(seedSupplier, "seedSupplier is null");
      Objects.requireNonNull(accumulator, "accumulator is null");
      return RxJavaPlugins.onAssembly(new FlowableScanSeed<>(this, seedSupplier, accumulator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> serialize() {
      return RxJavaPlugins.onAssembly(new FlowableSerialized<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> share() {
      return this.publish().refCount();
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Maybe<T> singleElement() {
      return RxJavaPlugins.onAssembly(new FlowableSingleMaybe<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> single(@NonNull T defaultItem) {
      Objects.requireNonNull(defaultItem, "defaultItem is null");
      return RxJavaPlugins.onAssembly(new FlowableSingleSingle<>(this, defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<T> singleOrError() {
      return RxJavaPlugins.onAssembly(new FlowableSingleSingle<>(this, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> skip(long count) {
      if (count < 0L) {
         throw new IllegalArgumentException("count >= 0 expected but it was " + count);
      } else {
         return count == 0L ? RxJavaPlugins.onAssembly(this) : RxJavaPlugins.onAssembly(new FlowableSkip<>(this, count));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> skip(long time, @NonNull TimeUnit unit) {
      return this.skipUntil(timer(time, unit));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> skip(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.skipUntil(timer(time, unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> skipLast(int count) {
      if (count < 0) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      } else {
         return count == 0 ? RxJavaPlugins.onAssembly(this) : RxJavaPlugins.onAssembly(new FlowableSkipLast<>(this, count));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> skipLast(long time, @NonNull TimeUnit unit) {
      return this.skipLast(time, unit, Schedulers.computation(), false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> skipLast(long time, @NonNull TimeUnit unit, boolean delayError) {
      return this.skipLast(time, unit, Schedulers.computation(), delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> skipLast(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.skipLast(time, unit, scheduler, false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> skipLast(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean delayError) {
      return this.skipLast(time, unit, scheduler, delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> skipLast(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean delayError, int bufferSize) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      int s = bufferSize << 1;
      return RxJavaPlugins.onAssembly(new FlowableSkipLastTimed<>(this, time, unit, scheduler, s, delayError));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> skipUntil(@NonNull Publisher<U> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableSkipUntil<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> skipWhile(@NonNull Predicate<? super T> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableSkipWhile<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> sorted() {
      return this.toList().toFlowable().map(Functions.listSorter(Functions.naturalComparator())).flatMapIterable(Functions.identity());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> sorted(@NonNull Comparator<? super T> comparator) {
      Objects.requireNonNull(comparator, "comparator is null");
      return this.toList().toFlowable().map(Functions.listSorter(comparator)).flatMapIterable(Functions.identity());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> startWithIterable(@NonNull Iterable<? extends T> items) {
      return concatArray(fromIterable(items), this);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Flowable<T> startWith(@NonNull CompletableSource other) {
      Objects.requireNonNull(other, "other is null");
      return concat(Completable.wrap(other).toFlowable(), this);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Flowable<T> startWith(@NonNull SingleSource<T> other) {
      Objects.requireNonNull(other, "other is null");
      return concat(Single.wrap(other).toFlowable(), this);
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.FULL)
   @NonNull
   public final Flowable<T> startWith(@NonNull MaybeSource<T> other) {
      Objects.requireNonNull(other, "other is null");
      return concat(Maybe.wrap(other).toFlowable(), this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> startWith(@NonNull Publisher<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return concatArray(other, this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> startWithItem(@NonNull T item) {
      Objects.requireNonNull(item, "item is null");
      return concatArray(just(item), this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @SafeVarargs
   @NonNull
   public final Flowable<T> startWithArray(@NonNull T... items) {
      Flowable<T> fromArray = fromArray(items);
      return fromArray == empty() ? RxJavaPlugins.onAssembly(this) : concatArray(fromArray, this);
   }

   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable subscribe() {
      return this.subscribe(Functions.emptyConsumer(), Functions.ON_ERROR_MISSING, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable subscribe(@NonNull Consumer<? super T> onNext) {
      return this.subscribe(onNext, Functions.ON_ERROR_MISSING, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable subscribe(@NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError) {
      return this.subscribe(onNext, onError, Functions.EMPTY_ACTION);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable subscribe(@NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError, @NonNull Action onComplete) {
      Objects.requireNonNull(onNext, "onNext is null");
      Objects.requireNonNull(onError, "onError is null");
      Objects.requireNonNull(onComplete, "onComplete is null");
      LambdaSubscriber<T> ls = new LambdaSubscriber<>(onNext, onError, onComplete, FlowableInternalHelper.RequestMax.INSTANCE);
      this.subscribe(ls);
      return ls;
   }

   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final Disposable subscribe(
      @NonNull Consumer<? super T> onNext, @NonNull Consumer<? super Throwable> onError, @NonNull Action onComplete, @NonNull DisposableContainer container
   ) {
      Objects.requireNonNull(onNext, "onNext is null");
      Objects.requireNonNull(onError, "onError is null");
      Objects.requireNonNull(onComplete, "onComplete is null");
      Objects.requireNonNull(container, "container is null");
      DisposableAutoReleaseSubscriber<T> subscriber = new DisposableAutoReleaseSubscriber<>(container, onNext, onError, onComplete);
      container.add(subscriber);
      this.subscribe(subscriber);
      return subscriber;
   }

   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   public final void subscribe(@NonNull Subscriber<? super T> subscriber) {
      if (subscriber instanceof FlowableSubscriber) {
         this.subscribe((FlowableSubscriber<? super T>)subscriber);
      } else {
         Objects.requireNonNull(subscriber, "subscriber is null");
         this.subscribe(new StrictSubscriber<>(subscriber));
      }
   }

   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   public final void subscribe(@NonNull FlowableSubscriber<? super T> subscriber) {
      Objects.requireNonNull(subscriber, "subscriber is null");

      try {
         Subscriber<? super T> flowableSubscriber = RxJavaPlugins.onSubscribe(this, subscriber);
         Objects.requireNonNull(
            flowableSubscriber,
            "The RxJavaPlugins.onSubscribe hook returned a null FlowableSubscriber. Please check the handler provided to RxJavaPlugins.setOnFlowableSubscribe for invalid null returns. Further reading: https://github.com/ReactiveX/RxJava/wiki/Plugins"
         );
         this.subscribeActual(flowableSubscriber);
      } catch (NullPointerException e) {
         throw e;
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         RxJavaPlugins.onError(e);
         NullPointerException npe = new NullPointerException("Actually not, but can't throw other exceptions due to RS");
         npe.initCause(e);
         throw npe;
      }
   }

   protected abstract void subscribeActual(@NonNull Subscriber<? super T> subscriber);

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final <E extends Subscriber<? super T>> E subscribeWith(E subscriber) {
      this.subscribe(subscriber);
      return subscriber;
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> subscribeOn(@NonNull Scheduler scheduler) {
      Objects.requireNonNull(scheduler, "scheduler is null");
      return this.subscribeOn(scheduler, !(this instanceof FlowableCreate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> subscribeOn(@NonNull Scheduler scheduler, boolean requestOn) {
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableSubscribeOn<>(this, scheduler, requestOn));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> switchIfEmpty(@NonNull Publisher<? extends T> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchIfEmpty<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper) {
      return this.switchMap(mapper, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMap(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, int bufferSize) {
      return this.switchMap0(mapper, bufferSize, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Completable switchMapCompletable(@NonNull Function<? super T, ? extends CompletableSource> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchMapCompletable<>(this, mapper, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Completable switchMapCompletableDelayError(@NonNull Function<? super T, ? extends CompletableSource> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchMapCompletable<>(this, mapper, true));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMapDelayError(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper) {
      return this.switchMapDelayError(mapper, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMapDelayError(@NonNull Function<? super T, ? extends Publisher<? extends R>> mapper, int bufferSize) {
      return this.switchMap0(mapper, bufferSize, true);
   }

   <R> Flowable<R> switchMap0(Function<? super T, @NonNull ? extends Publisher<? extends R>> mapper, int bufferSize, boolean delayError) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      if (this instanceof ScalarSupplier) {
         T v = ((ScalarSupplier)this).get();
         return v == null ? empty() : FlowableScalarXMap.scalarXMap(v, mapper);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableSwitchMap<>(this, mapper, bufferSize, delayError));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMapMaybe(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchMapMaybe<>(this, mapper, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMapMaybeDelayError(@NonNull Function<? super T, ? extends MaybeSource<? extends R>> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchMapMaybe<>(this, mapper, true));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMapSingle(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchMapSingle<>(this, mapper, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> switchMapSingleDelayError(@NonNull Function<? super T, ? extends SingleSource<? extends R>> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableSwitchMapSingle<>(this, mapper, true));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> take(long count) {
      if (count < 0L) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableTake<>(this, count));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> take(long time, @NonNull TimeUnit unit) {
      return this.takeUntil(timer(time, unit));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> take(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.takeUntil(timer(time, unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> takeLast(int count) {
      if (count < 0) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      } else if (count == 0) {
         return RxJavaPlugins.onAssembly(new FlowableIgnoreElements<>(this));
      } else {
         return count == 1 ? RxJavaPlugins.onAssembly(new FlowableTakeLastOne<>(this)) : RxJavaPlugins.onAssembly(new FlowableTakeLast<>(this, count));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> takeLast(long count, long time, @NonNull TimeUnit unit) {
      return this.takeLast(count, time, unit, Schedulers.computation(), false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> takeLast(long count, long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.takeLast(count, time, unit, scheduler, false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> takeLast(long count, long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean delayError, int bufferSize) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      if (count < 0L) {
         throw new IllegalArgumentException("count >= 0 required but it was " + count);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableTakeLastTimed<>(this, count, time, unit, scheduler, bufferSize, delayError));
      }
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> takeLast(long time, @NonNull TimeUnit unit) {
      return this.takeLast(time, unit, Schedulers.computation(), false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> takeLast(long time, @NonNull TimeUnit unit, boolean delayError) {
      return this.takeLast(time, unit, Schedulers.computation(), delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> takeLast(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.takeLast(time, unit, scheduler, false, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> takeLast(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean delayError) {
      return this.takeLast(time, unit, scheduler, delayError, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> takeLast(long time, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean delayError, int bufferSize) {
      return this.takeLast(Long.MAX_VALUE, time, unit, scheduler, delayError, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> takeUntil(@NonNull Predicate<? super T> stopPredicate) {
      Objects.requireNonNull(stopPredicate, "stopPredicate is null");
      return RxJavaPlugins.onAssembly(new FlowableTakeUntilPredicate<>(this, stopPredicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <U> Flowable<T> takeUntil(@NonNull Publisher<U> other) {
      Objects.requireNonNull(other, "other is null");
      return RxJavaPlugins.onAssembly(new FlowableTakeUntil<>(this, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<T> takeWhile(@NonNull Predicate<? super T> predicate) {
      Objects.requireNonNull(predicate, "predicate is null");
      return RxJavaPlugins.onAssembly(new FlowableTakeWhile<>(this, predicate));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> throttleFirst(long windowDuration, @NonNull TimeUnit unit) {
      return this.throttleFirst(windowDuration, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> throttleFirst(long skipDuration, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableThrottleFirstTimed<>(this, skipDuration, unit, scheduler, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   @Experimental
   public final Flowable<T> throttleFirst(long skipDuration, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, @NonNull Consumer<? super T> onDropped) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(onDropped, "onDropped is null");
      return RxJavaPlugins.onAssembly(new FlowableThrottleFirstTimed<>(this, skipDuration, unit, scheduler, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> throttleLast(long intervalDuration, @NonNull TimeUnit unit) {
      return this.sample(intervalDuration, unit);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> throttleLast(long intervalDuration, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.sample(intervalDuration, unit, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   @Experimental
   public final Flowable<T> throttleLast(long intervalDuration, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, @NonNull Consumer<? super T> onDropped) {
      return this.sample(intervalDuration, unit, scheduler, false, onDropped);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> throttleLatest(long timeout, @NonNull TimeUnit unit) {
      return this.throttleLatest(timeout, unit, Schedulers.computation(), false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> throttleLatest(long timeout, @NonNull TimeUnit unit, boolean emitLast) {
      return this.throttleLatest(timeout, unit, Schedulers.computation(), emitLast);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> throttleLatest(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.throttleLatest(timeout, unit, scheduler, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> throttleLatest(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean emitLast) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableThrottleLatest<>(this, timeout, unit, scheduler, emitLast, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   @Experimental
   public final Flowable<T> throttleLatest(
      long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, boolean emitLast, @NonNull Consumer<? super T> onDropped
   ) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(onDropped, "onDropped is null");
      return RxJavaPlugins.onAssembly(new FlowableThrottleLatest<>(this, timeout, unit, scheduler, emitLast, onDropped));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> throttleWithTimeout(long timeout, @NonNull TimeUnit unit) {
      return this.debounce(timeout, unit);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> throttleWithTimeout(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.debounce(timeout, unit, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   @Experimental
   public final Flowable<T> throttleWithTimeout(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, @NonNull Consumer<? super T> onDropped) {
      return this.debounce(timeout, unit, scheduler, onDropped);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timeInterval() {
      return this.timeInterval(TimeUnit.MILLISECONDS, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timeInterval(@NonNull Scheduler scheduler) {
      return this.timeInterval(TimeUnit.MILLISECONDS, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timeInterval(@NonNull TimeUnit unit) {
      return this.timeInterval(unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timeInterval(@NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableTimeInterval<>(this, unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <V> Flowable<T> timeout(@NonNull Function<? super T, ? extends Publisher<V>> itemTimeoutIndicator) {
      return this.timeout0(null, itemTimeoutIndicator, null);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <V> Flowable<T> timeout(@NonNull Function<? super T, ? extends Publisher<V>> itemTimeoutIndicator, @NonNull Publisher<? extends T> fallback) {
      Objects.requireNonNull(fallback, "fallback is null");
      return this.timeout0(null, itemTimeoutIndicator, fallback);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> timeout(long timeout, @NonNull TimeUnit unit) {
      return this.timeout0(timeout, unit, null, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<T> timeout(long timeout, @NonNull TimeUnit unit, @NonNull Publisher<? extends T> fallback) {
      Objects.requireNonNull(fallback, "fallback is null");
      return this.timeout0(timeout, unit, fallback, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> timeout(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, @NonNull Publisher<? extends T> fallback) {
      Objects.requireNonNull(fallback, "fallback is null");
      return this.timeout0(timeout, unit, fallback, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> timeout(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.timeout0(timeout, unit, null, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<T> timeout(
      @NonNull Publisher<U> firstTimeoutIndicator, @NonNull Function<? super T, ? extends Publisher<V>> itemTimeoutIndicator
   ) {
      Objects.requireNonNull(firstTimeoutIndicator, "firstTimeoutIndicator is null");
      return this.timeout0(firstTimeoutIndicator, itemTimeoutIndicator, null);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<T> timeout(
      @NonNull Publisher<U> firstTimeoutIndicator,
      @NonNull Function<? super T, ? extends Publisher<V>> itemTimeoutIndicator,
      @NonNull Publisher<? extends T> fallback
   ) {
      Objects.requireNonNull(firstTimeoutIndicator, "firstTimeoutIndicator is null");
      Objects.requireNonNull(fallback, "fallback is null");
      return this.timeout0(firstTimeoutIndicator, itemTimeoutIndicator, fallback);
   }

   private Flowable<T> timeout0(long timeout, TimeUnit unit, Publisher<? extends T> fallback, Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableTimeoutTimed<>(this, timeout, unit, scheduler, fallback));
   }

   private <U, V> Flowable<T> timeout0(
      Publisher<U> firstTimeoutIndicator, Function<? super T, @NonNull ? extends Publisher<V>> itemTimeoutIndicator, Publisher<? extends T> fallback
   ) {
      Objects.requireNonNull(itemTimeoutIndicator, "itemTimeoutIndicator is null");
      return RxJavaPlugins.onAssembly(new FlowableTimeout<>(this, firstTimeoutIndicator, itemTimeoutIndicator, fallback));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timestamp() {
      return this.timestamp(TimeUnit.MILLISECONDS, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timestamp(@NonNull Scheduler scheduler) {
      return this.timestamp(TimeUnit.MILLISECONDS, scheduler);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timestamp(@NonNull TimeUnit unit) {
      return this.timestamp(unit, Schedulers.computation());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Timed<T>> timestamp(@NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return this.map(Functions.timestampWith(unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.SPECIAL)
   @SchedulerSupport("none")
   public final <R> R to(@NonNull FlowableConverter<T, ? extends R> converter) {
      return (R)Objects.requireNonNull(converter, "converter is null").apply(this);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<List<T>> toList() {
      return RxJavaPlugins.onAssembly(new FlowableToListSingle<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<List<T>> toList(int capacityHint) {
      ObjectHelper.verifyPositive(capacityHint, "capacityHint");
      return RxJavaPlugins.onAssembly(new FlowableToListSingle<>(this, Functions.createArrayList(capacityHint)));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <U extends Collection<? super T>> Single<U> toList(@NonNull Supplier<U> collectionSupplier) {
      Objects.requireNonNull(collectionSupplier, "collectionSupplier is null");
      return RxJavaPlugins.onAssembly(new FlowableToListSingle<>(this, collectionSupplier));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Single<Map<K, T>> toMap(@NonNull Function<? super T, ? extends K> keySelector) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      return this.collect(HashMapSupplier.asSupplier(), Functions.toMapKeySelector(keySelector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Single<Map<K, V>> toMap(@NonNull Function<? super T, ? extends K> keySelector, @NonNull Function<? super T, ? extends V> valueSelector) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      Objects.requireNonNull(valueSelector, "valueSelector is null");
      return this.collect(HashMapSupplier.asSupplier(), Functions.toMapKeyValueSelector(keySelector, valueSelector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Single<Map<K, V>> toMap(
      @NonNull Function<? super T, ? extends K> keySelector,
      @NonNull Function<? super T, ? extends V> valueSelector,
      @NonNull Supplier<? extends Map<K, V>> mapSupplier
   ) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      Objects.requireNonNull(valueSelector, "valueSelector is null");
      return this.collect(mapSupplier, Functions.toMapKeyValueSelector(keySelector, valueSelector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K> Single<Map<K, Collection<T>>> toMultimap(@NonNull Function<? super T, ? extends K> keySelector) {
      Function<T, T> valueSelector = Functions.identity();
      Supplier<Map<K, Collection<T>>> mapSupplier = HashMapSupplier.asSupplier();
      Function<K, List<T>> collectionFactory = ArrayListSupplier.asFunction();
      return this.toMultimap(keySelector, valueSelector, mapSupplier, collectionFactory);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Single<Map<K, Collection<V>>> toMultimap(
      @NonNull Function<? super T, ? extends K> keySelector, @NonNull Function<? super T, ? extends V> valueSelector
   ) {
      Supplier<Map<K, Collection<V>>> mapSupplier = HashMapSupplier.asSupplier();
      Function<K, List<V>> collectionFactory = (Function<K, List<V>>)ArrayListSupplier.asFunction();
      return this.toMultimap(keySelector, valueSelector, mapSupplier, collectionFactory);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Single<Map<K, Collection<V>>> toMultimap(
      @NonNull Function<? super T, ? extends K> keySelector,
      @NonNull Function<? super T, ? extends V> valueSelector,
      @NonNull Supplier<? extends Map<K, Collection<V>>> mapSupplier,
      @NonNull Function<? super K, ? extends Collection<? super V>> collectionFactory
   ) {
      Objects.requireNonNull(keySelector, "keySelector is null");
      Objects.requireNonNull(valueSelector, "valueSelector is null");
      Objects.requireNonNull(mapSupplier, "mapSupplier is null");
      Objects.requireNonNull(collectionFactory, "collectionFactory is null");
      return this.collect(mapSupplier, Functions.toMultimapKeyValueSelector(keySelector, valueSelector, collectionFactory));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <K, V> Single<Map<K, Collection<V>>> toMultimap(
      @NonNull Function<? super T, ? extends K> keySelector,
      @NonNull Function<? super T, ? extends V> valueSelector,
      @NonNull Supplier<Map<K, Collection<V>>> mapSupplier
   ) {
      return this.toMultimap(keySelector, valueSelector, mapSupplier, ArrayListSupplier.asFunction());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Observable<T> toObservable() {
      return RxJavaPlugins.onAssembly(new ObservableFromPublisher<>(this));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<List<T>> toSortedList() {
      return this.toSortedList(Functions.naturalComparator());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<List<T>> toSortedList(@NonNull Comparator<? super T> comparator) {
      Objects.requireNonNull(comparator, "comparator is null");
      return this.toList().map(Functions.listSorter(comparator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<List<T>> toSortedList(@NonNull Comparator<? super T> comparator, int capacityHint) {
      Objects.requireNonNull(comparator, "comparator is null");
      return this.toList(capacityHint).map(Functions.listSorter(comparator));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final Single<List<T>> toSortedList(int capacityHint) {
      return this.toSortedList(Functions.naturalComparator(), capacityHint);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<T> unsubscribeOn(@NonNull Scheduler scheduler) {
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableUnsubscribeOn<>(this, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Flowable<T>> window(long count) {
      return this.window(count, count, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Flowable<T>> window(long count, long skip) {
      return this.window(count, skip, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Flowable<Flowable<T>> window(long count, long skip, int bufferSize) {
      ObjectHelper.verifyPositive(skip, "skip");
      ObjectHelper.verifyPositive(count, "count");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableWindow<>(this, count, skip, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, long timeskip, @NonNull TimeUnit unit) {
      return this.window(timespan, timeskip, unit, Schedulers.computation(), bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, long timeskip, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.window(timespan, timeskip, unit, scheduler, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, long timeskip, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, int bufferSize) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      ObjectHelper.verifyPositive(timespan, "timespan");
      ObjectHelper.verifyPositive(timeskip, "timeskip");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(unit, "unit is null");
      return RxJavaPlugins.onAssembly(new FlowableWindowTimed<>(this, timespan, timeskip, unit, scheduler, Long.MAX_VALUE, bufferSize, false));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit) {
      return this.window(timespan, unit, Schedulers.computation(), Long.MAX_VALUE, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit, long count) {
      return this.window(timespan, unit, Schedulers.computation(), count, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("io.reactivex:computation")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit, long count, boolean restart) {
      return this.window(timespan, unit, Schedulers.computation(), count, restart);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.window(timespan, unit, scheduler, Long.MAX_VALUE, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, long count) {
      return this.window(timespan, unit, scheduler, count, false);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, long count, boolean restart) {
      return this.window(timespan, unit, scheduler, count, restart, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("custom")
   @NonNull
   public final Flowable<Flowable<T>> window(long timespan, @NonNull TimeUnit unit, @NonNull Scheduler scheduler, long count, boolean restart, int bufferSize) {
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      Objects.requireNonNull(scheduler, "scheduler is null");
      Objects.requireNonNull(unit, "unit is null");
      ObjectHelper.verifyPositive(count, "count");
      return RxJavaPlugins.onAssembly(new FlowableWindowTimed<>(this, timespan, timespan, unit, scheduler, count, bufferSize, restart));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <B> Flowable<Flowable<T>> window(@NonNull Publisher<B> boundaryIndicator) {
      return this.window(boundaryIndicator, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <B> Flowable<Flowable<T>> window(@NonNull Publisher<B> boundaryIndicator, int bufferSize) {
      Objects.requireNonNull(boundaryIndicator, "boundaryIndicator is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableWindowBoundary<>(this, boundaryIndicator, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<Flowable<T>> window(
      @NonNull Publisher<U> openingIndicator, @NonNull Function<? super U, ? extends Publisher<V>> closingIndicator
   ) {
      return this.window(openingIndicator, closingIndicator, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.ERROR)
   @SchedulerSupport("none")
   @NonNull
   public final <U, V> Flowable<Flowable<T>> window(
      @NonNull Publisher<U> openingIndicator, @NonNull Function<? super U, ? extends Publisher<V>> closingIndicator, int bufferSize
   ) {
      Objects.requireNonNull(openingIndicator, "openingIndicator is null");
      Objects.requireNonNull(closingIndicator, "closingIndicator is null");
      ObjectHelper.verifyPositive(bufferSize, "bufferSize");
      return RxJavaPlugins.onAssembly(new FlowableWindowBoundarySelector<>(this, openingIndicator, closingIndicator, bufferSize));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> withLatestFrom(@NonNull Publisher<? extends U> other, @NonNull BiFunction<? super T, ? super U, ? extends R> combiner) {
      Objects.requireNonNull(other, "other is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return RxJavaPlugins.onAssembly(new FlowableWithLatestFrom<>(this, combiner, other));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <T1, T2, R> Flowable<R> withLatestFrom(
      @NonNull Publisher<T1> source1, @NonNull Publisher<T2> source2, @NonNull Function3<? super T, ? super T1, ? super T2, R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      Function<Object[], R> f = Functions.toFunction(combiner);
      return this.withLatestFrom(new Publisher[]{source1, source2}, f);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <T1, T2, T3, R> Flowable<R> withLatestFrom(
      @NonNull Publisher<T1> source1,
      @NonNull Publisher<T2> source2,
      @NonNull Publisher<T3> source3,
      @NonNull Function4<? super T, ? super T1, ? super T2, ? super T3, R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      Function<Object[], R> f = Functions.toFunction(combiner);
      return this.withLatestFrom(new Publisher[]{source1, source2, source3}, f);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <T1, T2, T3, T4, R> Flowable<R> withLatestFrom(
      @NonNull Publisher<T1> source1,
      @NonNull Publisher<T2> source2,
      @NonNull Publisher<T3> source3,
      @NonNull Publisher<T4> source4,
      @NonNull Function5<? super T, ? super T1, ? super T2, ? super T3, ? super T4, R> combiner
   ) {
      Objects.requireNonNull(source1, "source1 is null");
      Objects.requireNonNull(source2, "source2 is null");
      Objects.requireNonNull(source3, "source3 is null");
      Objects.requireNonNull(source4, "source4 is null");
      Objects.requireNonNull(combiner, "combiner is null");
      Function<Object[], R> f = Functions.toFunction(combiner);
      return this.withLatestFrom(new Publisher[]{source1, source2, source3, source4}, f);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> withLatestFrom(@NonNull Publisher<?>[] others, @NonNull Function<? super Object[], R> combiner) {
      Objects.requireNonNull(others, "others is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return RxJavaPlugins.onAssembly(new FlowableWithLatestFromMany<>(this, others, combiner));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> withLatestFrom(@NonNull Iterable<? extends Publisher<?>> others, @NonNull Function<? super Object[], R> combiner) {
      Objects.requireNonNull(others, "others is null");
      Objects.requireNonNull(combiner, "combiner is null");
      return RxJavaPlugins.onAssembly(new FlowableWithLatestFromMany<>(this, others, combiner));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> zipWith(@NonNull Iterable<U> other, @NonNull BiFunction<? super T, ? super U, ? extends R> zipper) {
      Objects.requireNonNull(other, "other is null");
      Objects.requireNonNull(zipper, "zipper is null");
      return RxJavaPlugins.onAssembly(new FlowableZipIterable<>(this, other, zipper));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> zipWith(@NonNull Publisher<? extends U> other, @NonNull BiFunction<? super T, ? super U, ? extends R> zipper) {
      Objects.requireNonNull(other, "other is null");
      return zip(this, other, zipper);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> zipWith(
      @NonNull Publisher<? extends U> other, @NonNull BiFunction<? super T, ? super U, ? extends R> zipper, boolean delayError
   ) {
      return zip(this, other, zipper, delayError);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <U, R> Flowable<R> zipWith(
      @NonNull Publisher<? extends U> other, @NonNull BiFunction<? super T, ? super U, ? extends R> zipper, boolean delayError, int bufferSize
   ) {
      return zip(this, other, zipper, delayError, bufferSize);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final TestSubscriber<T> test() {
      TestSubscriber<T> ts = new TestSubscriber<>();
      this.subscribe(ts);
      return ts;
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final TestSubscriber<T> test(long initialRequest) {
      TestSubscriber<T> ts = new TestSubscriber<>(initialRequest);
      this.subscribe(ts);
      return ts;
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final TestSubscriber<T> test(long initialRequest, boolean cancel) {
      TestSubscriber<T> ts = new TestSubscriber<>(initialRequest);
      if (cancel) {
         ts.cancel();
      }

      this.subscribe(ts);
      return ts;
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromOptional(@NonNull Optional<T> optional) {
      Objects.requireNonNull(optional, "optional is null");
      return optional.<Flowable<T>>map(Flowable::just).orElseGet(Flowable::empty);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromCompletionStage(@NonNull CompletionStage<T> stage) {
      Objects.requireNonNull(stage, "stage is null");
      return RxJavaPlugins.onAssembly(new FlowableFromCompletionStage<>(stage));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public static <T> Flowable<T> fromStream(@NonNull Stream<T> stream) {
      Objects.requireNonNull(stream, "stream is null");
      return RxJavaPlugins.onAssembly(new FlowableFromStream<>(stream));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> mapOptional(@NonNull Function<? super T, Optional<? extends R>> mapper) {
      Objects.requireNonNull(mapper, "mapper is null");
      return RxJavaPlugins.onAssembly(new FlowableMapOptional<>(this, mapper));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final <R, A> Single<R> collect(@NonNull Collector<? super T, A, R> collector) {
      Objects.requireNonNull(collector, "collector is null");
      return RxJavaPlugins.onAssembly(new FlowableCollectWithCollectorSingle<>(this, collector));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final CompletionStage<T> firstStage(@Nullable T defaultItem) {
      return this.subscribeWith(new FlowableFirstStageSubscriber<>(true, defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final CompletionStage<T> singleStage(@Nullable T defaultItem) {
      return this.subscribeWith(new FlowableSingleStageSubscriber<>(true, defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.UNBOUNDED_IN)
   @SchedulerSupport("none")
   @NonNull
   public final CompletionStage<T> lastStage(@Nullable T defaultItem) {
      return this.subscribeWith(new FlowableLastStageSubscriber<>(true, defaultItem));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final CompletionStage<T> firstOrErrorStage() {
      return this.subscribeWith(new FlowableFirstStageSubscriber<>(false, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final CompletionStage<T> singleOrErrorStage() {
      return this.subscribeWith(new FlowableSingleStageSubscriber<>(false, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final CompletionStage<T> lastOrErrorStage() {
      return this.subscribeWith(new FlowableLastStageSubscriber<>(false, null));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Stream<T> blockingStream() {
      return this.blockingStream(bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final Stream<T> blockingStream(int prefetch) {
      Iterator<T> iterator = this.blockingIterable(prefetch).iterator();
      return StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, 0), false).onClose(((Disposable)iterator)::dispose);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapStream(@NonNull Function<? super T, ? extends Stream<? extends R>> mapper) {
      return this.flatMapStream(mapper, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> concatMapStream(@NonNull Function<? super T, ? extends Stream<? extends R>> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableFlatMapStream<>(this, mapper, prefetch));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMapStream(@NonNull Function<? super T, ? extends Stream<? extends R>> mapper) {
      return this.flatMapStream(mapper, bufferSize());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.FULL)
   @SchedulerSupport("none")
   @NonNull
   public final <R> Flowable<R> flatMapStream(@NonNull Function<? super T, ? extends Stream<? extends R>> mapper, int prefetch) {
      Objects.requireNonNull(mapper, "mapper is null");
      ObjectHelper.verifyPositive(prefetch, "prefetch");
      return RxJavaPlugins.onAssembly(new FlowableFlatMapStream<>(this, mapper, prefetch));
   }
}
