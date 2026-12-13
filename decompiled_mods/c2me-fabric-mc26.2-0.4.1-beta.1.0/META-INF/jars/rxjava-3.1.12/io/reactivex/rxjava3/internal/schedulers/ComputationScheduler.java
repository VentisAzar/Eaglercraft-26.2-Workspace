package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.disposables.ListCompositeDisposable;
import io.reactivex.rxjava3.internal.functions.ObjectHelper;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class ComputationScheduler extends Scheduler implements SchedulerMultiWorkerSupport {
   static final ComputationScheduler.FixedSchedulerPool NONE;
   private static final String THREAD_NAME_PREFIX = "RxComputationThreadPool";
   static final RxThreadFactory THREAD_FACTORY;
   static final String KEY_MAX_THREADS = "rx3.computation-threads";
   static final int MAX_THREADS = cap(Runtime.getRuntime().availableProcessors(), Integer.getInteger("rx3.computation-threads", 0));
   static final ComputationScheduler.PoolWorker SHUTDOWN_WORKER = new ComputationScheduler.PoolWorker(new RxThreadFactory("RxComputationShutdown"));
   final ThreadFactory threadFactory;
   final AtomicReference<ComputationScheduler.FixedSchedulerPool> pool;
   private static final String KEY_COMPUTATION_PRIORITY = "rx3.computation-priority";

   static int cap(int cpuCount, int paramThreads) {
      return paramThreads > 0 && paramThreads <= cpuCount ? paramThreads : cpuCount;
   }

   public ComputationScheduler() {
      this(THREAD_FACTORY);
   }

   public ComputationScheduler(ThreadFactory threadFactory) {
      this.threadFactory = threadFactory;
      this.pool = new AtomicReference<>(NONE);
      this.start();
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return new ComputationScheduler.EventLoopWorker(this.pool.get().getEventLoop());
   }

   @Override
   public void createWorkers(int number, SchedulerMultiWorkerSupport.WorkerCallback callback) {
      ObjectHelper.verifyPositive(number, "number > 0 required");
      this.pool.get().createWorkers(number, callback);
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run, long delay, TimeUnit unit) {
      ComputationScheduler.PoolWorker w = this.pool.get().getEventLoop();
      return w.scheduleDirect(run, delay, unit);
   }

   @NonNull
   @Override
   public Disposable schedulePeriodicallyDirect(@NonNull Runnable run, long initialDelay, long period, TimeUnit unit) {
      ComputationScheduler.PoolWorker w = this.pool.get().getEventLoop();
      return w.schedulePeriodicallyDirect(run, initialDelay, period, unit);
   }

   @Override
   public void start() {
      ComputationScheduler.FixedSchedulerPool update = new ComputationScheduler.FixedSchedulerPool(MAX_THREADS, this.threadFactory);
      if (!this.pool.compareAndSet(NONE, update)) {
         update.shutdown();
      }
   }

   @Override
   public void shutdown() {
      ComputationScheduler.FixedSchedulerPool curr = this.pool.getAndSet(NONE);
      if (curr != NONE) {
         curr.shutdown();
      }
   }

   static {
      SHUTDOWN_WORKER.dispose();
      int priority = Math.max(1, Math.min(10, Integer.getInteger("rx3.computation-priority", 5)));
      THREAD_FACTORY = new RxThreadFactory("RxComputationThreadPool", priority, true);
      NONE = new ComputationScheduler.FixedSchedulerPool(0, THREAD_FACTORY);
      NONE.shutdown();
   }

   static final class EventLoopWorker extends Scheduler.Worker {
      private final ListCompositeDisposable serial;
      private final CompositeDisposable timed;
      private final ListCompositeDisposable both;
      private final ComputationScheduler.PoolWorker poolWorker;
      volatile boolean disposed;

      EventLoopWorker(ComputationScheduler.PoolWorker poolWorker) {
         this.poolWorker = poolWorker;
         this.serial = new ListCompositeDisposable();
         this.timed = new CompositeDisposable();
         this.both = new ListCompositeDisposable();
         this.both.add(this.serial);
         this.both.add(this.timed);
      }

      @Override
      public void dispose() {
         if (!this.disposed) {
            this.disposed = true;
            this.both.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable action) {
         return this.disposed ? EmptyDisposable.INSTANCE : this.poolWorker.scheduleActual(action, 0L, TimeUnit.MILLISECONDS, this.serial);
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable action, long delayTime, @NonNull TimeUnit unit) {
         return this.disposed ? EmptyDisposable.INSTANCE : this.poolWorker.scheduleActual(action, delayTime, unit, this.timed);
      }
   }

   static final class FixedSchedulerPool implements SchedulerMultiWorkerSupport {
      final int cores;
      final ComputationScheduler.PoolWorker[] eventLoops;
      long n;

      FixedSchedulerPool(int maxThreads, ThreadFactory threadFactory) {
         this.cores = maxThreads;
         this.eventLoops = new ComputationScheduler.PoolWorker[maxThreads];

         for (int i = 0; i < maxThreads; i++) {
            this.eventLoops[i] = new ComputationScheduler.PoolWorker(threadFactory);
         }
      }

      public ComputationScheduler.PoolWorker getEventLoop() {
         int c = this.cores;
         return c == 0 ? ComputationScheduler.SHUTDOWN_WORKER : this.eventLoops[(int)(this.n++ % c)];
      }

      public void shutdown() {
         for (ComputationScheduler.PoolWorker w : this.eventLoops) {
            w.dispose();
         }
      }

      @Override
      public void createWorkers(int number, SchedulerMultiWorkerSupport.WorkerCallback callback) {
         int c = this.cores;
         if (c == 0) {
            for (int i = 0; i < number; i++) {
               callback.onWorker(i, ComputationScheduler.SHUTDOWN_WORKER);
            }
         } else {
            int index = (int)this.n % c;

            for (int i = 0; i < number; i++) {
               callback.onWorker(i, new ComputationScheduler.EventLoopWorker(this.eventLoops[index]));
               if (++index == c) {
                  index = 0;
               }
            }

            this.n = index;
         }
      }
   }

   static final class PoolWorker extends NewThreadWorker {
      PoolWorker(ThreadFactory threadFactory) {
         super(threadFactory);
      }
   }
}
