package io.reactivex.rxjava3.plugins;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.exceptions.OnErrorNotImplementedException;
import io.reactivex.rxjava3.exceptions.QueueOverflowException;
import io.reactivex.rxjava3.exceptions.UndeliverableException;
import io.reactivex.rxjava3.flowables.ConnectableFlowable;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.BooleanSupplier;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.schedulers.ComputationScheduler;
import io.reactivex.rxjava3.internal.schedulers.ExecutorScheduler;
import io.reactivex.rxjava3.internal.schedulers.IoScheduler;
import io.reactivex.rxjava3.internal.schedulers.NewThreadScheduler;
import io.reactivex.rxjava3.internal.schedulers.SingleScheduler;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.observables.ConnectableObservable;
import io.reactivex.rxjava3.parallel.ParallelFlowable;
import java.lang.Thread.UncaughtExceptionHandler;
import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadFactory;
import org.reactivestreams.Subscriber;

public final class RxJavaPlugins {
   @Nullable
   static volatile Consumer<? super Throwable> errorHandler;
   @Nullable
   static volatile Function<? super Runnable, ? extends Runnable> onScheduleHandler;
   @Nullable
   static volatile Function<? super Supplier<Scheduler>, ? extends Scheduler> onInitComputationHandler;
   @Nullable
   static volatile Function<? super Supplier<Scheduler>, ? extends Scheduler> onInitSingleHandler;
   @Nullable
   static volatile Function<? super Supplier<Scheduler>, ? extends Scheduler> onInitIoHandler;
   @Nullable
   static volatile Function<? super Supplier<Scheduler>, ? extends Scheduler> onInitNewThreadHandler;
   @Nullable
   static volatile Function<? super Scheduler, ? extends Scheduler> onComputationHandler;
   @Nullable
   static volatile Function<? super Scheduler, ? extends Scheduler> onSingleHandler;
   @Nullable
   static volatile Function<? super Scheduler, ? extends Scheduler> onIoHandler;
   @Nullable
   static volatile Function<? super Scheduler, ? extends Scheduler> onNewThreadHandler;
   @Nullable
   static volatile Function<? super Flowable, ? extends Flowable> onFlowableAssembly;
   @Nullable
   static volatile Function<? super ConnectableFlowable, ? extends ConnectableFlowable> onConnectableFlowableAssembly;
   @Nullable
   static volatile Function<? super Observable, ? extends Observable> onObservableAssembly;
   @Nullable
   static volatile Function<? super ConnectableObservable, ? extends ConnectableObservable> onConnectableObservableAssembly;
   @Nullable
   static volatile Function<? super Maybe, ? extends Maybe> onMaybeAssembly;
   @Nullable
   static volatile Function<? super Single, ? extends Single> onSingleAssembly;
   @Nullable
   static volatile Function<? super Completable, ? extends Completable> onCompletableAssembly;
   @Nullable
   static volatile Function<? super ParallelFlowable, ? extends ParallelFlowable> onParallelAssembly;
   @Nullable
   static volatile BiFunction<? super Flowable, @NonNull ? super Subscriber, @NonNull ? extends Subscriber> onFlowableSubscribe;
   @Nullable
   static volatile BiFunction<? super Maybe, @NonNull ? super MaybeObserver, @NonNull ? extends MaybeObserver> onMaybeSubscribe;
   @Nullable
   static volatile BiFunction<? super Observable, @NonNull ? super Observer, @NonNull ? extends Observer> onObservableSubscribe;
   @Nullable
   static volatile BiFunction<? super Single, @NonNull ? super SingleObserver, @NonNull ? extends SingleObserver> onSingleSubscribe;
   @Nullable
   static volatile BiFunction<? super Completable, @NonNull ? super CompletableObserver, @NonNull ? extends CompletableObserver> onCompletableSubscribe;
   @Nullable
   static volatile BiFunction<? super ParallelFlowable, @NonNull ? super Subscriber[], @NonNull ? extends Subscriber[]> onParallelSubscribe;
   @Nullable
   static volatile BooleanSupplier onBeforeBlocking;
   static volatile boolean lockdown;
   static volatile boolean failNonBlockingScheduler;

   public static void lockdown() {
      lockdown = true;
   }

   public static boolean isLockdown() {
      return lockdown;
   }

   public static void setFailOnNonBlockingScheduler(boolean enable) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      failNonBlockingScheduler = enable;
   }

   public static boolean isFailOnNonBlockingScheduler() {
      return failNonBlockingScheduler;
   }

   @Nullable
   public static Function<? super Scheduler, ? extends Scheduler> getComputationSchedulerHandler() {
      return onComputationHandler;
   }

   @Nullable
   public static Consumer<? super Throwable> getErrorHandler() {
      return errorHandler;
   }

   @Nullable
   public static Function<? super Supplier<Scheduler>, ? extends Scheduler> getInitComputationSchedulerHandler() {
      return onInitComputationHandler;
   }

   @Nullable
   public static Function<? super Supplier<Scheduler>, ? extends Scheduler> getInitIoSchedulerHandler() {
      return onInitIoHandler;
   }

   @Nullable
   public static Function<? super Supplier<Scheduler>, ? extends Scheduler> getInitNewThreadSchedulerHandler() {
      return onInitNewThreadHandler;
   }

   @Nullable
   public static Function<? super Supplier<Scheduler>, ? extends Scheduler> getInitSingleSchedulerHandler() {
      return onInitSingleHandler;
   }

   @Nullable
   public static Function<? super Scheduler, ? extends Scheduler> getIoSchedulerHandler() {
      return onIoHandler;
   }

   @Nullable
   public static Function<? super Scheduler, ? extends Scheduler> getNewThreadSchedulerHandler() {
      return onNewThreadHandler;
   }

   @Nullable
   public static Function<? super Runnable, ? extends Runnable> getScheduleHandler() {
      return onScheduleHandler;
   }

   @Nullable
   public static Function<? super Scheduler, ? extends Scheduler> getSingleSchedulerHandler() {
      return onSingleHandler;
   }

   @NonNull
   public static Scheduler initComputationScheduler(@NonNull Supplier<Scheduler> defaultScheduler) {
      Objects.requireNonNull(defaultScheduler, "Scheduler Supplier can't be null");
      Function<? super Supplier<Scheduler>, ? extends Scheduler> f = onInitComputationHandler;
      return f == null ? callRequireNonNull(defaultScheduler) : applyRequireNonNull(f, defaultScheduler);
   }

   @NonNull
   public static Scheduler initIoScheduler(@NonNull Supplier<Scheduler> defaultScheduler) {
      Objects.requireNonNull(defaultScheduler, "Scheduler Supplier can't be null");
      Function<? super Supplier<Scheduler>, ? extends Scheduler> f = onInitIoHandler;
      return f == null ? callRequireNonNull(defaultScheduler) : applyRequireNonNull(f, defaultScheduler);
   }

   @NonNull
   public static Scheduler initNewThreadScheduler(@NonNull Supplier<Scheduler> defaultScheduler) {
      Objects.requireNonNull(defaultScheduler, "Scheduler Supplier can't be null");
      Function<? super Supplier<Scheduler>, ? extends Scheduler> f = onInitNewThreadHandler;
      return f == null ? callRequireNonNull(defaultScheduler) : applyRequireNonNull(f, defaultScheduler);
   }

   @NonNull
   public static Scheduler initSingleScheduler(@NonNull Supplier<Scheduler> defaultScheduler) {
      Objects.requireNonNull(defaultScheduler, "Scheduler Supplier can't be null");
      Function<? super Supplier<Scheduler>, ? extends Scheduler> f = onInitSingleHandler;
      return f == null ? callRequireNonNull(defaultScheduler) : applyRequireNonNull(f, defaultScheduler);
   }

   @NonNull
   public static Scheduler onComputationScheduler(@NonNull Scheduler defaultScheduler) {
      Function<? super Scheduler, ? extends Scheduler> f = onComputationHandler;
      return f == null ? defaultScheduler : apply(f, defaultScheduler);
   }

   public static void onError(@NonNull Throwable error) {
      Consumer<? super Throwable> f = errorHandler;
      if (error == null) {
         error = ExceptionHelper.createNullPointerException("onError called with a null Throwable.");
      } else if (!isBug(error)) {
         error = new UndeliverableException(error);
      }

      if (f != null) {
         try {
            f.accept(error);
            return;
         } catch (Throwable e) {
            e.printStackTrace();
            uncaught(e);
         }
      }

      error.printStackTrace();
      uncaught(error);
   }

   static boolean isBug(Throwable error) {
      if (error instanceof OnErrorNotImplementedException) {
         return true;
      } else if (error instanceof MissingBackpressureException) {
         return true;
      } else if (error instanceof QueueOverflowException) {
         return true;
      } else if (error instanceof IllegalStateException) {
         return true;
      } else if (error instanceof NullPointerException) {
         return true;
      } else {
         return error instanceof IllegalArgumentException ? true : error instanceof CompositeException;
      }
   }

   static void uncaught(@NonNull Throwable error) {
      Thread currentThread = Thread.currentThread();
      UncaughtExceptionHandler handler = currentThread.getUncaughtExceptionHandler();
      handler.uncaughtException(currentThread, error);
   }

   @NonNull
   public static Scheduler onIoScheduler(@NonNull Scheduler defaultScheduler) {
      Function<? super Scheduler, ? extends Scheduler> f = onIoHandler;
      return f == null ? defaultScheduler : apply(f, defaultScheduler);
   }

   @NonNull
   public static Scheduler onNewThreadScheduler(@NonNull Scheduler defaultScheduler) {
      Function<? super Scheduler, ? extends Scheduler> f = onNewThreadHandler;
      return f == null ? defaultScheduler : apply(f, defaultScheduler);
   }

   @NonNull
   public static Runnable onSchedule(@NonNull Runnable run) {
      Objects.requireNonNull(run, "run is null");
      Function<? super Runnable, ? extends Runnable> f = onScheduleHandler;
      return f == null ? run : apply(f, run);
   }

   @NonNull
   public static Scheduler onSingleScheduler(@NonNull Scheduler defaultScheduler) {
      Function<? super Scheduler, ? extends Scheduler> f = onSingleHandler;
      return f == null ? defaultScheduler : apply(f, defaultScheduler);
   }

   public static void reset() {
      setErrorHandler(null);
      setScheduleHandler(null);
      setComputationSchedulerHandler(null);
      setInitComputationSchedulerHandler(null);
      setIoSchedulerHandler(null);
      setInitIoSchedulerHandler(null);
      setSingleSchedulerHandler(null);
      setInitSingleSchedulerHandler(null);
      setNewThreadSchedulerHandler(null);
      setInitNewThreadSchedulerHandler(null);
      setOnFlowableAssembly(null);
      setOnFlowableSubscribe(null);
      setOnObservableAssembly(null);
      setOnObservableSubscribe(null);
      setOnSingleAssembly(null);
      setOnSingleSubscribe(null);
      setOnCompletableAssembly(null);
      setOnCompletableSubscribe(null);
      setOnConnectableFlowableAssembly(null);
      setOnConnectableObservableAssembly(null);
      setOnMaybeAssembly(null);
      setOnMaybeSubscribe(null);
      setOnParallelAssembly(null);
      setOnParallelSubscribe(null);
      setFailOnNonBlockingScheduler(false);
      setOnBeforeBlocking(null);
   }

   public static void setComputationSchedulerHandler(@Nullable Function<? super Scheduler, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onComputationHandler = handler;
   }

   public static void setErrorHandler(@Nullable Consumer<? super Throwable> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      errorHandler = handler;
   }

   public static void setInitComputationSchedulerHandler(@Nullable Function<? super Supplier<Scheduler>, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onInitComputationHandler = handler;
   }

   public static void setInitIoSchedulerHandler(@Nullable Function<? super Supplier<Scheduler>, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onInitIoHandler = handler;
   }

   public static void setInitNewThreadSchedulerHandler(@Nullable Function<? super Supplier<Scheduler>, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onInitNewThreadHandler = handler;
   }

   public static void setInitSingleSchedulerHandler(@Nullable Function<? super Supplier<Scheduler>, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onInitSingleHandler = handler;
   }

   public static void setIoSchedulerHandler(@Nullable Function<? super Scheduler, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onIoHandler = handler;
   }

   public static void setNewThreadSchedulerHandler(@Nullable Function<? super Scheduler, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onNewThreadHandler = handler;
   }

   public static void setScheduleHandler(@Nullable Function<? super Runnable, ? extends Runnable> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onScheduleHandler = handler;
   }

   public static void setSingleSchedulerHandler(@Nullable Function<? super Scheduler, ? extends Scheduler> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onSingleHandler = handler;
   }

   static void unlock() {
      lockdown = false;
   }

   @Nullable
   public static Function<? super Completable, ? extends Completable> getOnCompletableAssembly() {
      return onCompletableAssembly;
   }

   @Nullable
   public static BiFunction<? super Completable, @NonNull ? super CompletableObserver, @NonNull ? extends CompletableObserver> getOnCompletableSubscribe() {
      return onCompletableSubscribe;
   }

   @Nullable
   public static Function<? super Flowable, ? extends Flowable> getOnFlowableAssembly() {
      return onFlowableAssembly;
   }

   @Nullable
   public static Function<? super ConnectableFlowable, ? extends ConnectableFlowable> getOnConnectableFlowableAssembly() {
      return onConnectableFlowableAssembly;
   }

   @Nullable
   public static BiFunction<? super Flowable, @NonNull ? super Subscriber, @NonNull ? extends Subscriber> getOnFlowableSubscribe() {
      return onFlowableSubscribe;
   }

   @Nullable
   public static BiFunction<? super Maybe, @NonNull ? super MaybeObserver, @NonNull ? extends MaybeObserver> getOnMaybeSubscribe() {
      return onMaybeSubscribe;
   }

   @Nullable
   public static Function<? super Maybe, ? extends Maybe> getOnMaybeAssembly() {
      return onMaybeAssembly;
   }

   @Nullable
   public static Function<? super Single, ? extends Single> getOnSingleAssembly() {
      return onSingleAssembly;
   }

   @Nullable
   public static BiFunction<? super Single, @NonNull ? super SingleObserver, @NonNull ? extends SingleObserver> getOnSingleSubscribe() {
      return onSingleSubscribe;
   }

   @Nullable
   public static Function<? super Observable, ? extends Observable> getOnObservableAssembly() {
      return onObservableAssembly;
   }

   @Nullable
   public static Function<? super ConnectableObservable, ? extends ConnectableObservable> getOnConnectableObservableAssembly() {
      return onConnectableObservableAssembly;
   }

   @Nullable
   public static BiFunction<? super Observable, @NonNull ? super Observer, @NonNull ? extends Observer> getOnObservableSubscribe() {
      return onObservableSubscribe;
   }

   public static void setOnCompletableAssembly(@Nullable Function<? super Completable, ? extends Completable> onCompletableAssembly) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onCompletableAssembly = onCompletableAssembly;
   }

   public static void setOnCompletableSubscribe(
      @Nullable BiFunction<? super Completable, @NonNull ? super CompletableObserver, @NonNull ? extends CompletableObserver> onCompletableSubscribe
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onCompletableSubscribe = onCompletableSubscribe;
   }

   public static void setOnFlowableAssembly(@Nullable Function<? super Flowable, ? extends Flowable> onFlowableAssembly) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onFlowableAssembly = onFlowableAssembly;
   }

   public static void setOnMaybeAssembly(@Nullable Function<? super Maybe, ? extends Maybe> onMaybeAssembly) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onMaybeAssembly = onMaybeAssembly;
   }

   public static void setOnConnectableFlowableAssembly(
      @Nullable Function<? super ConnectableFlowable, ? extends ConnectableFlowable> onConnectableFlowableAssembly
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onConnectableFlowableAssembly = onConnectableFlowableAssembly;
   }

   public static void setOnFlowableSubscribe(
      @Nullable BiFunction<? super Flowable, @NonNull ? super Subscriber, @NonNull ? extends Subscriber> onFlowableSubscribe
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onFlowableSubscribe = onFlowableSubscribe;
   }

   public static void setOnMaybeSubscribe(@Nullable BiFunction<? super Maybe, @NonNull MaybeObserver, @NonNull ? extends MaybeObserver> onMaybeSubscribe) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onMaybeSubscribe = onMaybeSubscribe;
   }

   public static void setOnObservableAssembly(@Nullable Function<? super Observable, ? extends Observable> onObservableAssembly) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onObservableAssembly = onObservableAssembly;
   }

   public static void setOnConnectableObservableAssembly(
      @Nullable Function<? super ConnectableObservable, ? extends ConnectableObservable> onConnectableObservableAssembly
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onConnectableObservableAssembly = onConnectableObservableAssembly;
   }

   public static void setOnObservableSubscribe(
      @Nullable BiFunction<? super Observable, @NonNull ? super Observer, @NonNull ? extends Observer> onObservableSubscribe
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onObservableSubscribe = onObservableSubscribe;
   }

   public static void setOnSingleAssembly(@Nullable Function<? super Single, ? extends Single> onSingleAssembly) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onSingleAssembly = onSingleAssembly;
   }

   public static void setOnSingleSubscribe(
      @Nullable BiFunction<? super Single, @NonNull ? super SingleObserver, @NonNull ? extends SingleObserver> onSingleSubscribe
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      RxJavaPlugins.onSingleSubscribe = onSingleSubscribe;
   }

   @NonNull
   public static <T> Subscriber<? super T> onSubscribe(@NonNull Flowable<T> source, @NonNull Subscriber<? super T> subscriber) {
      BiFunction<? super Flowable, ? super Subscriber, ? extends Subscriber> f = onFlowableSubscribe;
      return f != null ? apply((BiFunction<? super Flowable, ? super Subscriber, Subscriber<? super T>>)f, source, subscriber) : subscriber;
   }

   @NonNull
   public static <T> Observer<? super T> onSubscribe(@NonNull Observable<T> source, @NonNull Observer<? super T> observer) {
      BiFunction<? super Observable, ? super Observer, ? extends Observer> f = onObservableSubscribe;
      return f != null ? apply((BiFunction<? super Observable, ? super Observer, Observer<? super T>>)f, source, observer) : observer;
   }

   @NonNull
   public static <T> SingleObserver<? super T> onSubscribe(@NonNull Single<T> source, @NonNull SingleObserver<? super T> observer) {
      BiFunction<? super Single, ? super SingleObserver, ? extends SingleObserver> f = onSingleSubscribe;
      return f != null ? apply((BiFunction<? super Single, ? super SingleObserver, SingleObserver<? super T>>)f, source, observer) : observer;
   }

   @NonNull
   public static CompletableObserver onSubscribe(@NonNull Completable source, @NonNull CompletableObserver observer) {
      BiFunction<? super Completable, ? super CompletableObserver, ? extends CompletableObserver> f = onCompletableSubscribe;
      return f != null ? apply(f, source, observer) : observer;
   }

   @NonNull
   public static <T> MaybeObserver<? super T> onSubscribe(@NonNull Maybe<T> source, @NonNull MaybeObserver<? super T> observer) {
      BiFunction<? super Maybe, ? super MaybeObserver, ? extends MaybeObserver> f = onMaybeSubscribe;
      return f != null ? apply((BiFunction<? super Maybe, ? super MaybeObserver, MaybeObserver<? super T>>)f, source, observer) : observer;
   }

   @NonNull
   public static <T> Subscriber<? super T>[] onSubscribe(@NonNull ParallelFlowable<T> source, @NonNull Subscriber<? super T>[] subscribers) {
      BiFunction<? super ParallelFlowable, ? super Subscriber[], ? extends Subscriber[]> f = onParallelSubscribe;
      return f != null ? apply((BiFunction<? super ParallelFlowable, ? super Subscriber[], Subscriber<? super T>[]>)f, source, subscribers) : subscribers;
   }

   @NonNull
   public static <T> Maybe<T> onAssembly(@NonNull Maybe<T> source) {
      Function<? super Maybe, ? extends Maybe> f = onMaybeAssembly;
      return f != null ? apply((Function<? super Maybe, Maybe<T>>)f, source) : source;
   }

   @NonNull
   public static <T> Flowable<T> onAssembly(@NonNull Flowable<T> source) {
      Function<? super Flowable, ? extends Flowable> f = onFlowableAssembly;
      return f != null ? apply((Function<? super Flowable, Flowable<T>>)f, source) : source;
   }

   @NonNull
   public static <T> ConnectableFlowable<T> onAssembly(@NonNull ConnectableFlowable<T> source) {
      Function<? super ConnectableFlowable, ? extends ConnectableFlowable> f = onConnectableFlowableAssembly;
      return f != null ? apply((Function<? super ConnectableFlowable, ConnectableFlowable<T>>)f, source) : source;
   }

   @NonNull
   public static <T> Observable<T> onAssembly(@NonNull Observable<T> source) {
      Function<? super Observable, ? extends Observable> f = onObservableAssembly;
      return f != null ? apply((Function<? super Observable, Observable<T>>)f, source) : source;
   }

   @NonNull
   public static <T> ConnectableObservable<T> onAssembly(@NonNull ConnectableObservable<T> source) {
      Function<? super ConnectableObservable, ? extends ConnectableObservable> f = onConnectableObservableAssembly;
      return f != null ? apply((Function<? super ConnectableObservable, ConnectableObservable<T>>)f, source) : source;
   }

   @NonNull
   public static <T> Single<T> onAssembly(@NonNull Single<T> source) {
      Function<? super Single, ? extends Single> f = onSingleAssembly;
      return f != null ? apply((Function<? super Single, Single<T>>)f, source) : source;
   }

   @NonNull
   public static Completable onAssembly(@NonNull Completable source) {
      Function<? super Completable, ? extends Completable> f = onCompletableAssembly;
      return f != null ? apply(f, source) : source;
   }

   public static void setOnParallelAssembly(@Nullable Function<? super ParallelFlowable, ? extends ParallelFlowable> handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onParallelAssembly = handler;
   }

   @Nullable
   public static Function<? super ParallelFlowable, ? extends ParallelFlowable> getOnParallelAssembly() {
      return onParallelAssembly;
   }

   public static void setOnParallelSubscribe(
      @Nullable BiFunction<? super ParallelFlowable, @NonNull ? super Subscriber[], @NonNull ? extends Subscriber[]> handler
   ) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onParallelSubscribe = handler;
   }

   @Nullable
   public static BiFunction<? super ParallelFlowable, @NonNull ? super Subscriber[], @NonNull ? extends Subscriber[]> getOnParallelSubscribe() {
      return onParallelSubscribe;
   }

   @NonNull
   public static <T> ParallelFlowable<T> onAssembly(@NonNull ParallelFlowable<T> source) {
      Function<? super ParallelFlowable, ? extends ParallelFlowable> f = onParallelAssembly;
      return f != null ? apply((Function<? super ParallelFlowable, ParallelFlowable<T>>)f, source) : source;
   }

   public static boolean onBeforeBlocking() {
      BooleanSupplier f = onBeforeBlocking;
      if (f != null) {
         try {
            return f.getAsBoolean();
         } catch (Throwable ex) {
            throw ExceptionHelper.wrapOrThrow(ex);
         }
      } else {
         return false;
      }
   }

   public static void setOnBeforeBlocking(@Nullable BooleanSupplier handler) {
      if (lockdown) {
         throw new IllegalStateException("Plugins can't be changed anymore");
      }

      onBeforeBlocking = handler;
   }

   @Nullable
   public static BooleanSupplier getOnBeforeBlocking() {
      return onBeforeBlocking;
   }

   @NonNull
   public static Scheduler createComputationScheduler(@NonNull ThreadFactory threadFactory) {
      return new ComputationScheduler(Objects.requireNonNull(threadFactory, "threadFactory is null"));
   }

   @NonNull
   public static Scheduler createIoScheduler(@NonNull ThreadFactory threadFactory) {
      return new IoScheduler(Objects.requireNonNull(threadFactory, "threadFactory is null"));
   }

   @NonNull
   public static Scheduler createNewThreadScheduler(@NonNull ThreadFactory threadFactory) {
      return new NewThreadScheduler(Objects.requireNonNull(threadFactory, "threadFactory is null"));
   }

   @NonNull
   public static Scheduler createSingleScheduler(@NonNull ThreadFactory threadFactory) {
      return new SingleScheduler(Objects.requireNonNull(threadFactory, "threadFactory is null"));
   }

   @NonNull
   public static Scheduler createExecutorScheduler(@NonNull Executor executor, boolean interruptibleWorker, boolean fair) {
      return new ExecutorScheduler(executor, interruptibleWorker, fair);
   }

   @NonNull
   static <T, R> R apply(@NonNull Function<T, R> f, @NonNull T t) {
      try {
         return f.apply(t);
      } catch (Throwable ex) {
         throw ExceptionHelper.wrapOrThrow(ex);
      }
   }

   @NonNull
   static <T, U, R> R apply(@NonNull BiFunction<T, U, R> f, @NonNull T t, @NonNull U u) {
      try {
         return f.apply(t, u);
      } catch (Throwable ex) {
         throw ExceptionHelper.wrapOrThrow(ex);
      }
   }

   @NonNull
   static Scheduler callRequireNonNull(@NonNull Supplier<Scheduler> s) {
      try {
         return Objects.requireNonNull(s.get(), "Scheduler Supplier result can't be null");
      } catch (Throwable ex) {
         throw ExceptionHelper.wrapOrThrow(ex);
      }
   }

   @NonNull
   static Scheduler applyRequireNonNull(@NonNull Function<? super Supplier<Scheduler>, ? extends Scheduler> f, Supplier<Scheduler> s) {
      return Objects.requireNonNull(apply(f, s), "Scheduler Supplier result can't be null");
   }

   private RxJavaPlugins() {
      throw new IllegalStateException("No instances!");
   }
}
