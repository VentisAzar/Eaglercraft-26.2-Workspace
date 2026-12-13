package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.disposables.DisposableContainer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.SchedulerRunnableIntrospection;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ExecutorScheduler extends Scheduler {
   final boolean interruptibleWorker;
   final boolean fair;
   @NonNull
   final Executor executor;

   public ExecutorScheduler(@NonNull Executor executor, boolean interruptibleWorker, boolean fair) {
      this.executor = executor;
      this.interruptibleWorker = interruptibleWorker;
      this.fair = fair;
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return new ExecutorScheduler.ExecutorWorker(this.executor, this.interruptibleWorker, this.fair);
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run) {
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);

      try {
         if (this.executor instanceof ExecutorService) {
            ScheduledDirectTask task = new ScheduledDirectTask(decoratedRun, this.interruptibleWorker);
            Future<?> f = ((ExecutorService)this.executor).submit(task);
            task.setFuture(f);
            return task;
         } else if (this.interruptibleWorker) {
            ExecutorScheduler.ExecutorWorker.InterruptibleRunnable interruptibleTask = new ExecutorScheduler.ExecutorWorker.InterruptibleRunnable(
               decoratedRun, null
            );
            this.executor.execute(interruptibleTask);
            return interruptibleTask;
         } else {
            ExecutorScheduler.ExecutorWorker.BooleanRunnable br = new ExecutorScheduler.ExecutorWorker.BooleanRunnable(decoratedRun);
            this.executor.execute(br);
            return br;
         }
      } catch (RejectedExecutionException ex) {
         RxJavaPlugins.onError(ex);
         return EmptyDisposable.INSTANCE;
      }
   }

   @NonNull
   @Override
   public Disposable scheduleDirect(@NonNull Runnable run, final long delay, final TimeUnit unit) {
      Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
      if (this.executor instanceof ScheduledExecutorService) {
         try {
            ScheduledDirectTask task = new ScheduledDirectTask(decoratedRun, this.interruptibleWorker);
            Future<?> f = ((ScheduledExecutorService)this.executor).schedule(task, delay, unit);
            task.setFuture(f);
            return task;
         } catch (RejectedExecutionException ex) {
            RxJavaPlugins.onError(ex);
            return EmptyDisposable.INSTANCE;
         }
      } else {
         ExecutorScheduler.DelayedRunnable dr = new ExecutorScheduler.DelayedRunnable(decoratedRun);
         Disposable delayed = ExecutorScheduler.SingleHolder.HELPER.scheduleDirect(new ExecutorScheduler.DelayedDispose(dr), delay, unit);
         dr.timed.replace(delayed);
         return dr;
      }
   }

   @NonNull
   @Override
   public Disposable schedulePeriodicallyDirect(@NonNull Runnable run, long initialDelay, long period, TimeUnit unit) {
      if (this.executor instanceof ScheduledExecutorService) {
         Runnable decoratedRun = RxJavaPlugins.onSchedule(run);

         try {
            ScheduledDirectPeriodicTask task = new ScheduledDirectPeriodicTask(decoratedRun, this.interruptibleWorker);
            Future<?> f = ((ScheduledExecutorService)this.executor).scheduleAtFixedRate(task, initialDelay, period, unit);
            task.setFuture(f);
            return task;
         } catch (RejectedExecutionException ex) {
            RxJavaPlugins.onError(ex);
            return EmptyDisposable.INSTANCE;
         }
      } else {
         return super.schedulePeriodicallyDirect(run, initialDelay, period, unit);
      }
   }

   final class DelayedDispose implements Runnable {
      private final ExecutorScheduler.DelayedRunnable dr;

      DelayedDispose(ExecutorScheduler.DelayedRunnable dr) {
         this.dr = dr;
      }

      @Override
      public void run() {
         this.dr.direct.replace(ExecutorScheduler.this.scheduleDirect(this.dr));
      }
   }

   static final class DelayedRunnable extends AtomicReference<Runnable> implements Runnable, Disposable, SchedulerRunnableIntrospection {
      private static final long serialVersionUID = -4101336210206799084L;
      final SequentialDisposable timed = new SequentialDisposable();
      final SequentialDisposable direct = new SequentialDisposable();

      DelayedRunnable(Runnable run) {
         super(run);
      }

      @Override
      public void run() {
         Runnable r = this.get();
         if (r != null) {
            try {
               try {
                  r.run();
               } finally {
                  this.lazySet(null);
                  this.timed.lazySet(DisposableHelper.DISPOSED);
                  this.direct.lazySet(DisposableHelper.DISPOSED);
               }
            } catch (Throwable ex) {
               RxJavaPlugins.onError(ex);
               throw ex;
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.get() == null;
      }

      @Override
      public void dispose() {
         if (this.getAndSet(null) != null) {
            this.timed.dispose();
            this.direct.dispose();
         }
      }

      @Override
      public Runnable getWrappedRunnable() {
         Runnable r = this.get();
         return r != null ? r : Functions.EMPTY_RUNNABLE;
      }
   }

   public static final class ExecutorWorker extends Scheduler.Worker implements Runnable {
      final boolean interruptibleWorker;
      final boolean fair;
      final Executor executor;
      final MpscLinkedQueue<Runnable> queue;
      volatile boolean disposed;
      final AtomicInteger wip = new AtomicInteger();
      final CompositeDisposable tasks = new CompositeDisposable();

      public ExecutorWorker(Executor executor, boolean interruptibleWorker, boolean fair) {
         this.executor = executor;
         this.queue = new MpscLinkedQueue<>();
         this.interruptibleWorker = interruptibleWorker;
         this.fair = fair;
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable run) {
         if (this.disposed) {
            return EmptyDisposable.INSTANCE;
         }

         Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
         Runnable task;
         Disposable disposable;
         if (this.interruptibleWorker) {
            ExecutorScheduler.ExecutorWorker.InterruptibleRunnable interruptibleTask = new ExecutorScheduler.ExecutorWorker.InterruptibleRunnable(
               decoratedRun, this.tasks
            );
            this.tasks.add(interruptibleTask);
            task = interruptibleTask;
            disposable = interruptibleTask;
         } else {
            ExecutorScheduler.ExecutorWorker.BooleanRunnable runnableTask = new ExecutorScheduler.ExecutorWorker.BooleanRunnable(decoratedRun);
            task = runnableTask;
            disposable = runnableTask;
         }

         this.queue.offer(task);
         if (this.wip.getAndIncrement() == 0) {
            try {
               this.executor.execute(this);
            } catch (RejectedExecutionException ex) {
               this.disposed = true;
               this.queue.clear();
               RxJavaPlugins.onError(ex);
               return EmptyDisposable.INSTANCE;
            }
         }

         return disposable;
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable run, long delay, @NonNull TimeUnit unit) {
         if (delay <= 0L) {
            return this.schedule(run);
         }

         if (this.disposed) {
            return EmptyDisposable.INSTANCE;
         }

         SequentialDisposable first = new SequentialDisposable();
         SequentialDisposable mar = new SequentialDisposable(first);
         Runnable decoratedRun = RxJavaPlugins.onSchedule(run);
         ScheduledRunnable sr = new ScheduledRunnable(
            new ExecutorScheduler.ExecutorWorker.SequentialDispose(mar, decoratedRun), this.tasks, this.interruptibleWorker
         );
         this.tasks.add(sr);
         if (this.executor instanceof ScheduledExecutorService) {
            try {
               Future<?> f = ((ScheduledExecutorService)this.executor).schedule(sr, delay, unit);
               sr.setFuture(f);
            } catch (RejectedExecutionException ex) {
               this.disposed = true;
               RxJavaPlugins.onError(ex);
               return EmptyDisposable.INSTANCE;
            }
         } else {
            Disposable d = ExecutorScheduler.SingleHolder.HELPER.scheduleDirect(sr, delay, unit);
            sr.setFuture(new DisposeOnCancel(d));
         }

         first.replace(sr);
         return mar;
      }

      @Override
      public void dispose() {
         if (!this.disposed) {
            this.disposed = true;
            this.tasks.dispose();
            if (this.wip.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.disposed;
      }

      @Override
      public void run() {
         if (this.fair) {
            this.runFair();
         } else {
            this.runEager();
         }
      }

      void runFair() {
         MpscLinkedQueue<Runnable> q = this.queue;
         if (this.disposed) {
            q.clear();
         } else {
            Runnable run = q.poll();
            run.run();
            if (this.disposed) {
               q.clear();
            } else {
               if (this.wip.decrementAndGet() != 0) {
                  this.executor.execute(this);
               }
            }
         }
      }

      void runEager() {
         int missed = 1;
         MpscLinkedQueue<Runnable> q = this.queue;

         label28:
         while (!this.disposed) {
            do {
               Runnable run = q.poll();
               if (run == null) {
                  if (this.disposed) {
                     q.clear();
                     return;
                  }

                  missed = this.wip.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
                  continue label28;
               }

               run.run();
            } while (!this.disposed);

            q.clear();
            return;
         }

         q.clear();
      }

      static final class BooleanRunnable extends AtomicBoolean implements Runnable, Disposable {
         private static final long serialVersionUID = -2421395018820541164L;
         final Runnable actual;

         BooleanRunnable(Runnable actual) {
            this.actual = actual;
         }

         @Override
         public void run() {
            if (!this.get()) {
               try {
                  this.actual.run();
               } catch (Throwable ex) {
                  RxJavaPlugins.onError(ex);
                  throw ex;
               } finally {
                  this.lazySet(true);
               }
            }
         }

         @Override
         public void dispose() {
            this.lazySet(true);
         }

         @Override
         public boolean isDisposed() {
            return this.get();
         }
      }

      static final class InterruptibleRunnable extends AtomicInteger implements Runnable, Disposable {
         private static final long serialVersionUID = -3603436687413320876L;
         final Runnable run;
         final DisposableContainer tasks;
         volatile Thread thread;
         static final int READY = 0;
         static final int RUNNING = 1;
         static final int FINISHED = 2;
         static final int INTERRUPTING = 3;
         static final int INTERRUPTED = 4;

         InterruptibleRunnable(Runnable run, DisposableContainer tasks) {
            this.run = run;
            this.tasks = tasks;
         }

         @Override
         public void run() {
            if (this.get() == 0) {
               this.thread = Thread.currentThread();
               if (this.compareAndSet(0, 1)) {
                  try {
                     this.run.run();
                  } catch (Throwable ex) {
                     RxJavaPlugins.onError(ex);
                     throw ex;
                  } finally {
                     this.thread = null;
                     if (this.compareAndSet(1, 2)) {
                        this.cleanup();
                     } else {
                        while (this.get() == 3) {
                           Thread.yield();
                        }

                        Thread.interrupted();
                     }
                  }
               } else {
                  this.thread = null;
               }
            }
         }

         @Override
         public void dispose() {
            while (true) {
               int state = this.get();
               if (state < 2) {
                  if (state == 0) {
                     if (!this.compareAndSet(0, 4)) {
                        continue;
                     }

                     this.cleanup();
                  } else {
                     if (!this.compareAndSet(1, 3)) {
                        continue;
                     }

                     Thread t = this.thread;
                     if (t != null) {
                        t.interrupt();
                        this.thread = null;
                     }

                     this.set(4);
                     this.cleanup();
                  }
               }

               return;
            }
         }

         void cleanup() {
            if (this.tasks != null) {
               this.tasks.delete(this);
            }
         }

         @Override
         public boolean isDisposed() {
            return this.get() >= 2;
         }
      }

      final class SequentialDispose implements Runnable {
         private final SequentialDisposable mar;
         private final Runnable decoratedRun;

         SequentialDispose(SequentialDisposable mar, Runnable decoratedRun) {
            this.mar = mar;
            this.decoratedRun = decoratedRun;
         }

         @Override
         public void run() {
            this.mar.replace(ExecutorWorker.this.schedule(this.decoratedRun));
         }
      }
   }

   static final class SingleHolder {
      static final Scheduler HELPER = Schedulers.single();
   }
}
