package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class TrampolineScheduler extends Scheduler {
   private static final TrampolineScheduler INSTANCE = new TrampolineScheduler();

   public static TrampolineScheduler instance() {
      return INSTANCE;
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return new TrampolineScheduler.TrampolineWorker();
   }

   TrampolineScheduler() {
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run) {
      RxJavaPlugins.onSchedule(run).run();
      return EmptyDisposable.INSTANCE;
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run, long delay, TimeUnit unit) {
      try {
         unit.sleep(delay);
         RxJavaPlugins.onSchedule(run).run();
      } catch (InterruptedException ex) {
         Thread.currentThread().interrupt();
         RxJavaPlugins.onError(ex);
      }

      return EmptyDisposable.INSTANCE;
   }

   static final class SleepingRunnable implements Runnable {
      private final Runnable run;
      private final TrampolineScheduler.TrampolineWorker worker;
      private final long execTime;

      SleepingRunnable(Runnable run, TrampolineScheduler.TrampolineWorker worker, long execTime) {
         this.run = run;
         this.worker = worker;
         this.execTime = execTime;
      }

      @Override
      public void run() {
         if (!this.worker.disposed) {
            long t = this.worker.now(TimeUnit.MILLISECONDS);
            if (this.execTime > t) {
               long delay = this.execTime - t;

               try {
                  Thread.sleep(delay);
               } catch (InterruptedException e) {
                  Thread.currentThread().interrupt();
                  RxJavaPlugins.onError(e);
                  return;
               }
            }

            if (!this.worker.disposed) {
               this.run.run();
            }
         }
      }
   }

   static final class TimedRunnable implements Comparable<TrampolineScheduler.TimedRunnable> {
      final Runnable run;
      final long execTime;
      final int count;
      volatile boolean disposed;

      TimedRunnable(Runnable run, Long execTime, int count) {
         this.run = run;
         this.execTime = execTime;
         this.count = count;
      }

      public int compareTo(TrampolineScheduler.TimedRunnable that) {
         int result = Long.compare(this.execTime, that.execTime);
         return result == 0 ? Integer.compare(this.count, that.count) : result;
      }
   }

   static final class TrampolineWorker extends Scheduler.Worker {
      final PriorityBlockingQueue<TrampolineScheduler.TimedRunnable> queue = new PriorityBlockingQueue<>();
      private final AtomicInteger wip = new AtomicInteger();
      final AtomicInteger counter = new AtomicInteger();
      volatile boolean disposed;

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable action) {
         return this.enqueue(action, this.now(TimeUnit.MILLISECONDS));
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable action, long delayTime, @NonNull TimeUnit unit) {
         long execTime = this.now(TimeUnit.MILLISECONDS) + unit.toMillis(delayTime);
         return this.enqueue(new TrampolineScheduler.SleepingRunnable(action, this, execTime), execTime);
      }

      Disposable enqueue(Runnable action, long execTime) {
         if (this.disposed) {
            return EmptyDisposable.INSTANCE;
         }

         TrampolineScheduler.TimedRunnable timedRunnable = new TrampolineScheduler.TimedRunnable(action, execTime, this.counter.incrementAndGet());
         this.queue.add(timedRunnable);
         if (this.wip.getAndIncrement() == 0) {
            int missed = 1;

            while (!this.disposed) {
               TrampolineScheduler.TimedRunnable polled = this.queue.poll();
               if (polled == null) {
                  missed = this.wip.addAndGet(-missed);
                  if (missed == 0) {
                     return EmptyDisposable.INSTANCE;
                  }
               } else if (!polled.disposed) {
                  polled.run.run();
               }
            }

            this.queue.clear();
            return EmptyDisposable.INSTANCE;
         } else {
            return Disposable.fromRunnable(new TrampolineScheduler.TrampolineWorker.AppendToQueueTask(timedRunnable));
         }
      }

      @Override
      public void dispose() {
         this.disposed = true;
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      final class AppendToQueueTask implements Runnable {
         final TrampolineScheduler.TimedRunnable timedRunnable;

         AppendToQueueTask(TrampolineScheduler.TimedRunnable timedRunnable) {
            this.timedRunnable = timedRunnable;
         }

         @Override
         public void run() {
            this.timedRunnable.disposed = true;
            TrampolineWorker.this.queue.remove(this.timedRunnable);
         }
      }
   }
}
