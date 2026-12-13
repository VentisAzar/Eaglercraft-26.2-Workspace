package io.reactivex.rxjava3.flowables;

import io.reactivex.rxjava3.annotations.BackpressureKind;
import io.reactivex.rxjava3.annotations.BackpressureSupport;
import io.reactivex.rxjava3.annotations.CheckReturnValue;
import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.SchedulerSupport;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableAutoConnect;
import io.reactivex.rxjava3.internal.operators.flowable.FlowableRefCount;
import io.reactivex.rxjava3.internal.util.ConnectConsumer;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public abstract class ConnectableFlowable<T> extends Flowable<T> {
   @SchedulerSupport("none")
   public abstract void connect(@NonNull Consumer<? super Disposable> connection);

   @SchedulerSupport("none")
   public abstract void reset();

   @SchedulerSupport("none")
   @NonNull
   public final Disposable connect() {
      ConnectConsumer cc = new ConnectConsumer();
      this.connect(cc);
      return cc.disposable;
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public Flowable<T> refCount() {
      return RxJavaPlugins.onAssembly(new FlowableRefCount<>(this));
   }

   @CheckReturnValue
   @SchedulerSupport("none")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final Flowable<T> refCount(int subscriberCount) {
      return this.refCount(subscriberCount, 0L, TimeUnit.NANOSECONDS, Schedulers.trampoline());
   }

   @CheckReturnValue
   @SchedulerSupport("io.reactivex:computation")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final Flowable<T> refCount(long timeout, @NonNull TimeUnit unit) {
      return this.refCount(1, timeout, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @SchedulerSupport("custom")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final Flowable<T> refCount(long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      return this.refCount(1, timeout, unit, scheduler);
   }

   @CheckReturnValue
   @SchedulerSupport("io.reactivex:computation")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final Flowable<T> refCount(int subscriberCount, long timeout, @NonNull TimeUnit unit) {
      return this.refCount(subscriberCount, timeout, unit, Schedulers.computation());
   }

   @CheckReturnValue
   @SchedulerSupport("custom")
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @NonNull
   public final Flowable<T> refCount(int subscriberCount, long timeout, @NonNull TimeUnit unit, @NonNull Scheduler scheduler) {
      ObjectHelper.verifyPositive(subscriberCount, "subscriberCount");
      Objects.requireNonNull(unit, "unit is null");
      Objects.requireNonNull(scheduler, "scheduler is null");
      return RxJavaPlugins.onAssembly(new FlowableRefCount<>(this, subscriberCount, timeout, unit, scheduler));
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public Flowable<T> autoConnect() {
      return this.autoConnect(1);
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public Flowable<T> autoConnect(int numberOfSubscribers) {
      return this.autoConnect(numberOfSubscribers, Functions.emptyConsumer());
   }

   @CheckReturnValue
   @BackpressureSupport(BackpressureKind.PASS_THROUGH)
   @SchedulerSupport("none")
   @NonNull
   public Flowable<T> autoConnect(int numberOfSubscribers, @NonNull Consumer<? super Disposable> connection) {
      Objects.requireNonNull(connection, "connection is null");
      if (numberOfSubscribers <= 0) {
         this.connect(connection);
         return RxJavaPlugins.onAssembly(this);
      } else {
         return RxJavaPlugins.onAssembly(new FlowableAutoConnect<>(this, numberOfSubscribers, connection));
      }
   }
}
