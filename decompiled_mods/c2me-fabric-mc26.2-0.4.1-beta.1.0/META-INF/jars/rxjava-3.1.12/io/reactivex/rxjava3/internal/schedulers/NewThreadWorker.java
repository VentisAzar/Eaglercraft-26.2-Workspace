package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.disposables.DisposableContainer;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

public class NewThreadWorker extends Scheduler.Worker {
   private final ScheduledExecutorService executor;
   volatile boolean disposed;

   public NewThreadWorker(ThreadFactory threadFactory) {
      this.executor = SchedulerPoolFactory.create(threadFactory);
   }

   @NonNull
   @Override
   public Disposable schedule(@NonNull final Runnable run) {
      return this.schedule(run, 0L, null);
   }

   @NonNull
   @Override
   public Disposable schedule(@NonNull final Runnable action, long delayTime, @NonNull TimeUnit unit) {
      return this.disposed ? EmptyDisposable.INSTANCE : this.scheduleActual(action, delayTime, unit, null);
   }

   public Disposable scheduleDirect(final Runnable run, long delayTime, TimeUnit unit) {
      ScheduledDirectTask task = new ScheduledDirectTask(RxJavaPlugins.onSchedule(run), true);

      try {
         Future<?> f;
         if (delayTime <= 0L) {
            f = this.executor.submit(task);
         } else {
            f = this.executor.schedule(task, delayTime, unit);
         }

         task.setFuture(f);
         return task;
      } catch (RejectedExecutionException ex) {
         RxJavaPlugins.onError(ex);
         return EmptyDisposable.INSTANCE;
      }
   }

   public Disposable schedulePeriodicallyDirect(Runnable run, long initialDelay, long period, TimeUnit unit) {
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
      if (period <= 0L) {
         InstantPeriodicTask periodicWrapper = new InstantPeriodicTask(decoratedRun, this.executor);

         try {
            Future<?> f;
            if (initialDelay <= 0L) {
               f = this.executor.submit(periodicWrapper);
            } else {
               f = this.executor.schedule(periodicWrapper, initialDelay, unit);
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
            Future<?> f = this.executor.scheduleAtFixedRate(task, initialDelay, period, unit);
            task.setFuture(f);
            return task;
         } catch (RejectedExecutionException ex) {
            RxJavaPlugins.onError(ex);
            return EmptyDisposable.INSTANCE;
         }
      }
   }

   @NonNull
   public ScheduledRunnable scheduleActual(final Runnable run, long delayTime, @NonNull TimeUnit unit, @Nullable DisposableContainer parent) {
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
      ScheduledRunnable sr = new ScheduledRunnable(decoratedRun, parent);
      if (parent != null && !parent.add(sr)) {
         return sr;
      }

      try {
         Future<?> f;
         if (delayTime <= 0L) {
            f = this.executor.submit(sr);
         } else {
            f = this.executor.schedule(sr, delayTime, unit);
         }

         sr.setFuture(f);
      } catch (RejectedExecutionException ex) {
         if (parent != null) {
            parent.remove(sr);
         }

         RxJavaPlugins.onError(ex);
      }

      return sr;
   }

   @Override
   public void dispose() {
      if (!this.disposed) {
         this.disposed = true;
         this.executor.shutdownNow();
      }
   }

   public void shutdown() {
      if (!this.disposed) {
         this.disposed = true;
         this.executor.shutdown();
      }
   }

   @Override
   public boolean isDisposed() {
      return this.disposed;
   }
}
