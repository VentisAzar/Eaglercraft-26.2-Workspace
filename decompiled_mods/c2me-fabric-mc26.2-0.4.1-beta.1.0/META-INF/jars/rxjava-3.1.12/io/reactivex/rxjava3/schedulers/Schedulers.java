package io.reactivex.rxjava3.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.schedulers.ComputationScheduler;
import io.reactivex.rxjava3.internal.schedulers.IoScheduler;
import io.reactivex.rxjava3.internal.schedulers.NewThreadScheduler;
import io.reactivex.rxjava3.internal.schedulers.SingleScheduler;
import io.reactivex.rxjava3.internal.schedulers.TrampolineScheduler;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.Executor;

public final class Schedulers {
   @NonNull
   static final Scheduler SINGLE = RxJavaPlugins.initSingleScheduler(new Schedulers.SingleTask());
   @NonNull
   static final Scheduler COMPUTATION = RxJavaPlugins.initComputationScheduler(new Schedulers.ComputationTask());
   @NonNull
   static final Scheduler IO = RxJavaPlugins.initIoScheduler(new Schedulers.IOTask());
   @NonNull
   static final Scheduler TRAMPOLINE = TrampolineScheduler.instance();
   @NonNull
   static final Scheduler NEW_THREAD = RxJavaPlugins.initNewThreadScheduler(new Schedulers.NewThreadTask());

   private Schedulers() {
      throw new IllegalStateException("No instances!");
   }

   @NonNull
   public static Scheduler computation() {
      return RxJavaPlugins.onComputationScheduler(COMPUTATION);
   }

   @NonNull
   public static Scheduler io() {
      return RxJavaPlugins.onIoScheduler(IO);
   }

   @NonNull
   public static Scheduler trampoline() {
      return TRAMPOLINE;
   }

   @NonNull
   public static Scheduler newThread() {
      return RxJavaPlugins.onNewThreadScheduler(NEW_THREAD);
   }

   @NonNull
   public static Scheduler single() {
      return RxJavaPlugins.onSingleScheduler(SINGLE);
   }

   @NonNull
   public static Scheduler from(@NonNull Executor executor) {
      return from(executor, false, false);
   }

   @NonNull
   public static Scheduler from(@NonNull Executor executor, boolean interruptibleWorker) {
      return from(executor, interruptibleWorker, false);
   }

   @NonNull
   public static Scheduler from(@NonNull Executor executor, boolean interruptibleWorker, boolean fair) {
      return RxJavaPlugins.createExecutorScheduler(executor, interruptibleWorker, fair);
   }

   public static void shutdown() {
      computation().shutdown();
      io().shutdown();
      newThread().shutdown();
      single().shutdown();
      trampoline().shutdown();
   }

   public static void start() {
      computation().start();
      io().start();
      newThread().start();
      single().start();
      trampoline().start();
   }

   static final class ComputationHolder {
      static final Scheduler DEFAULT = new ComputationScheduler();
   }

   static final class ComputationTask implements Supplier<Scheduler> {
      public Scheduler get() {
         return Schedulers.ComputationHolder.DEFAULT;
      }
   }

   static final class IOTask implements Supplier<Scheduler> {
      public Scheduler get() {
         return Schedulers.IoHolder.DEFAULT;
      }
   }

   static final class IoHolder {
      static final Scheduler DEFAULT = new IoScheduler();
   }

   static final class NewThreadHolder {
      static final Scheduler DEFAULT = new NewThreadScheduler();
   }

   static final class NewThreadTask implements Supplier<Scheduler> {
      public Scheduler get() {
         return Schedulers.NewThreadHolder.DEFAULT;
      }
   }

   static final class SingleHolder {
      static final Scheduler DEFAULT = new SingleScheduler();
   }

   static final class SingleTask implements Supplier<Scheduler> {
      public Scheduler get() {
         return Schedulers.SingleHolder.DEFAULT;
      }
   }
}
