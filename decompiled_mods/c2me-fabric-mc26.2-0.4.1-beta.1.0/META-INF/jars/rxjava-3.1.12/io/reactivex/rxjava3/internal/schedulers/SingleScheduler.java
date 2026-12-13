package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class SingleScheduler extends Scheduler {
   final ThreadFactory threadFactory;
   final AtomicReference<ScheduledExecutorService> executor = new AtomicReference<>();
   private static final String KEY_SINGLE_PRIORITY = "rx3.single-priority";
   private static final String THREAD_NAME_PREFIX = "RxSingleScheduler";
   static final RxThreadFactory SINGLE_THREAD_FACTORY;
   static final ScheduledExecutorService SHUTDOWN = Executors.newScheduledThreadPool(0);

   public SingleScheduler() {
      this(SINGLE_THREAD_FACTORY);
   }

   public SingleScheduler(ThreadFactory threadFactory) {
      this.threadFactory = threadFactory;
      this.executor.lazySet(createExecutor(threadFactory));
   }

   static ScheduledExecutorService createExecutor(ThreadFactory threadFactory) {
      return SchedulerPoolFactory.create(threadFactory);
   }

   @Override
   public void start() {
      ScheduledExecutorService next = null;

      ScheduledExecutorService current;
      do {
         current = this.executor.get();
         if (current != SHUTDOWN) {
            if (next != null) {
               next.shutdown();
            }

            return;
         }

         if (next == null) {
            next = createExecutor(this.threadFactory);
         }
      } while (!this.executor.compareAndSet(current, next));
   }

   @Override
   public void shutdown() {
      ScheduledExecutorService current = this.executor.getAndSet(SHUTDOWN);
      if (current != SHUTDOWN) {
         current.shutdownNow();
      }
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return new SingleScheduler.ScheduledWorker(this.executor.get());
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run, long delay, TimeUnit unit) {
      ScheduledDirectTask task = new ScheduledDirectTask(RxJavaPlugins.onSchedule(run), true);

      try {
         Future<?> f;
         if (delay <= 0L) {
            f = this.executor.get().submit(task);
         } else {
            f = this.executor.get().schedule(task, delay, unit);
         }

         task.setFuture(f);
         return task;
      } catch (RejectedExecutionException ex) {
         RxJavaPlugins.onError(ex);
         return EmptyDisposable.INSTANCE;
      }
   }

   @NonNull
   @Override
   public Disposable schedulePeriodicallyDirect(@NonNull Runnable run, long initialDelay, long period, TimeUnit unit) {
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
      if (period <= 0L) {
         ScheduledExecutorService exec = this.executor.get();
         InstantPeriodicTask periodicWrapper = new InstantPeriodicTask(decoratedRun, exec);

         try {
            Future<?> f;
            if (initialDelay <= 0L) {
               f = exec.submit(periodicWrapper);
            } else {
               f = exec.schedule(periodicWrapper, initialDelay, unit);
            }

            periodicWrapper.setFirst(f);
            return periodicWrapper;
         } catch (RejectedExecutionException ex) {
            RxJavaPlugins.onError(ex);
            return EmptyDisposable.INSTANCE;
         }
      } else {
         ScheduledDirectPeriodicTask task = new ScheduledDirectPeriodicTask(decoratedRun, true);

         try {
            Future<?> f = this.executor.get().scheduleAtFixedRate(task, initialDelay, period, unit);
            task.setFuture(f);
            return task;
         } catch (RejectedExecutionException ex) {
            RxJavaPlugins.onError(ex);
            return EmptyDisposable.INSTANCE;
         }
      }
   }

   static {
      SHUTDOWN.shutdown();
      int priority = Math.max(1, Math.min(10, Integer.getInteger("rx3.single-priority", 5)));
      SINGLE_THREAD_FACTORY = new RxThreadFactory("RxSingleScheduler", priority, true);
   }

   static final class ScheduledWorker extends Scheduler.Worker {
      final ScheduledExecutorService executor;
      final CompositeDisposable tasks;
      volatile boolean disposed;

      ScheduledWorker(ScheduledExecutorService executor) {
         this.executor = executor;
         this.tasks = new CompositeDisposable();
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable run, long delay, @NonNull TimeUnit unit) {
         if (this.disposed) {
            return EmptyDisposable.INSTANCE;
         }

         Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
         ScheduledRunnable sr = new ScheduledRunnable(decoratedRun, this.tasks);
         this.tasks.add(sr);

         try {
            Future<?> f;
            if (delay <= 0L) {
               f = this.executor.submit(sr);
            } else {
               f = this.executor.schedule(sr, delay, unit);
            }

            sr.setFuture(f);
            return sr;
         } catch (RejectedExecutionException ex) {
            this.dispose();
            RxJavaPlugins.onError(ex);
            return EmptyDisposable.INSTANCE;
         }
      }

      @Override
      public void dispose() {
         if (!this.disposed) {
            this.disposed = true;
            this.tasks.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }
   }
}
