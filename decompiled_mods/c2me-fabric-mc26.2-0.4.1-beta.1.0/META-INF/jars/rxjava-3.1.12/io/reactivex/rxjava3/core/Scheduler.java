package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.schedulers.NewThreadWorker;
import io.reactivex.rxjava3.internal.schedulers.SchedulerWhen;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.SchedulerRunnableIntrospection;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public abstract class Scheduler {
   static boolean IS_DRIFT_USE_NANOTIME = Boolean.getBoolean("rx3.scheduler.use-nanotime");
   static final long CLOCK_DRIFT_TOLERANCE_NANOSECONDS = computeClockDrift(
      Long.getLong("rx3.scheduler.drift-tolerance", 15L), System.getProperty("rx3.scheduler.drift-tolerance-unit", "minutes")
   );

   static long computeNow(TimeUnit unit) {
      return !IS_DRIFT_USE_NANOTIME ? unit.convert(System.currentTimeMillis(), TimeUnit.MILLISECONDS) : unit.convert(System.nanoTime(), TimeUnit.NANOSECONDS);
   }

   static long computeClockDrift(long time, String timeUnit) {
      if ("seconds".equalsIgnoreCase(timeUnit)) {
         return TimeUnit.SECONDS.toNanos(time);
      } else {
         return "milliseconds".equalsIgnoreCase(timeUnit) ? TimeUnit.MILLISECONDS.toNanos(time) : TimeUnit.MINUTES.toNanos(time);
      }
   }

   public static long clockDriftTolerance() {
      return CLOCK_DRIFT_TOLERANCE_NANOSECONDS;
   }

   @NonNull
   public abstract Scheduler.Worker createWorker();

   public long now(@NonNull TimeUnit unit) {
      return computeNow(unit);
   }

   public void start() {
   }

   public void shutdown() {
   }

   @NonNull
   public Disposable scheduleDirect(@NonNull Runnable run) {
      return this.scheduleDirect(run, 0L, TimeUnit.NANOSECONDS);
   }

   @NonNull
   public Disposable scheduleDirect(@NonNull Runnable run, long delay, @NonNull TimeUnit unit) {
      Scheduler.Worker w = this.createWorker();
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
      Scheduler.DisposeTask task = new Scheduler.DisposeTask(decoratedRun, w);
      w.schedule(task, delay, unit);
      return task;
   }

   @NonNull
   public Disposable schedulePeriodicallyDirect(@NonNull Runnable run, long initialDelay, long period, @NonNull TimeUnit unit) {
      Scheduler.Worker w = this.createWorker();
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
      Scheduler.PeriodicDirectTask periodicTask = new Scheduler.PeriodicDirectTask(decoratedRun, w);
      Disposable d = w.schedulePeriodically(periodicTask, initialDelay, period, unit);
      return d == EmptyDisposable.INSTANCE ? d : periodicTask;
   }

   @NonNull
   public <S extends Scheduler & Disposable> S when(@NonNull Function<Flowable<Flowable<Completable>>, Completable> combine) {
      Objects.requireNonNull(combine, "combine is null");
      return (S)(new SchedulerWhen(combine, this));
   }

   static final class DisposeTask implements Disposable, Runnable, SchedulerRunnableIntrospection {
      @NonNull
      final Runnable decoratedRun;
      @NonNull
      final Scheduler.Worker w;
      @Nullable
      Thread runner;

      DisposeTask(@NonNull Runnable decoratedRun, @NonNull Scheduler.Worker w) {
         this.decoratedRun = decoratedRun;
         this.w = w;
      }

      @Override
      public void run() {
         this.runner = Thread.currentThread();

         try {
            this.decoratedRun.run();
         } catch (Throwable ex) {
            RxJavaPlugins.onError(ex);
            throw ex;
         } finally {
            this.dispose();
            this.runner = null;
         }
      }

      @Override
      public void dispose() {
         if (this.runner == Thread.currentThread() && this.w instanceof NewThreadWorker) {
            ((NewThreadWorker)this.w).shutdown();
         } else {
            this.w.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.w.isDisposed();
      }

      @Override
      public Runnable getWrappedRunnable() {
         return this.decoratedRun;
      }
   }

   static final class PeriodicDirectTask implements Disposable, Runnable, SchedulerRunnableIntrospection {
      @NonNull
      final Runnable run;
      @NonNull
      final Scheduler.Worker worker;
      volatile boolean disposed;

      PeriodicDirectTask(@NonNull Runnable run, @NonNull Scheduler.Worker worker) {
         this.run = run;
         this.worker = worker;
      }

      @Override
      public void run() {
         if (!this.disposed) {
            try {
               this.run.run();
            } catch (Throwable ex) {
               this.dispose();
               RxJavaPlugins.onError(ex);
               throw ex;
            }
         }
      }

      @Override
      public void dispose() {
         this.disposed = true;
         this.worker.dispose();
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public Runnable getWrappedRunnable() {
         return this.run;
      }
   }

   public abstract static class Worker implements Disposable {
      @NonNull
      public Disposable schedule(@NonNull Runnable run) {
         return this.schedule(run, 0L, TimeUnit.NANOSECONDS);
      }

      @NonNull
      public abstract Disposable schedule(@NonNull Runnable run, long delay, @NonNull TimeUnit unit);

      @NonNull
      public Disposable schedulePeriodically(@NonNull Runnable run, final long initialDelay, final long period, @NonNull final TimeUnit unit) {
         SequentialDisposable first = new SequentialDisposable();
         SequentialDisposable sd = new SequentialDisposable(first);
         Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
         long periodInNanoseconds = unit.toNanos(period);
         long firstNowNanoseconds = this.now(TimeUnit.NANOSECONDS);
         long firstStartInNanoseconds = firstNowNanoseconds + unit.toNanos(initialDelay);
         Disposable d = this.schedule(
            new Scheduler.Worker.PeriodicTask(firstStartInNanoseconds, decoratedRun, firstNowNanoseconds, sd, periodInNanoseconds), initialDelay, unit
         );
         if (d == EmptyDisposable.INSTANCE) {
            return d;
         }

         first.replace(d);
         return sd;
      }

      public long now(@NonNull TimeUnit unit) {
         return Scheduler.computeNow(unit);
      }

      final class PeriodicTask implements Runnable, SchedulerRunnableIntrospection {
         @NonNull
         final Runnable decoratedRun;
         @NonNull
         final SequentialDisposable sd;
         final long periodInNanoseconds;
         long count;
         long lastNowNanoseconds;
         long startInNanoseconds;

         PeriodicTask(
            long firstStartInNanoseconds, @NonNull Runnable decoratedRun, long firstNowNanoseconds, @NonNull SequentialDisposable sd, long periodInNanoseconds
         ) {
            this.decoratedRun = decoratedRun;
            this.sd = sd;
            this.periodInNanoseconds = periodInNanoseconds;
            this.lastNowNanoseconds = firstNowNanoseconds;
            this.startInNanoseconds = firstStartInNanoseconds;
         }

         @Override
         public void run() {
            this.decoratedRun.run();
            if (!this.sd.isDisposed()) {
               long nowNanoseconds = Worker.this.now(TimeUnit.NANOSECONDS);
               long nextTick;
               if (nowNanoseconds + Scheduler.CLOCK_DRIFT_TOLERANCE_NANOSECONDS >= this.lastNowNanoseconds
                  && nowNanoseconds < this.lastNowNanoseconds + this.periodInNanoseconds + Scheduler.CLOCK_DRIFT_TOLERANCE_NANOSECONDS) {
                  nextTick = this.startInNanoseconds + ++this.count * this.periodInNanoseconds;
               } else {
                  nextTick = nowNanoseconds + this.periodInNanoseconds;
                  this.startInNanoseconds = nextTick - this.periodInNanoseconds * ++this.count;
               }

               this.lastNowNanoseconds = nowNanoseconds;
               long delay = nextTick - nowNanoseconds;
               this.sd.replace(Worker.this.schedule(this, delay, TimeUnit.NANOSECONDS));
            }
         }

         @Override
         public Runnable getWrappedRunnable() {
            return this.decoratedRun;
         }
      }
   }
}
