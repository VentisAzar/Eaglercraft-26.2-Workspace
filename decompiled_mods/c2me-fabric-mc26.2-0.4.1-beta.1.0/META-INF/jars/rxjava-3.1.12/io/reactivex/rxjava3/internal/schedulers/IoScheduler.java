package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public final class IoScheduler extends Scheduler {
   private static final String WORKER_THREAD_NAME_PREFIX = "RxCachedThreadScheduler";
   static final RxThreadFactory WORKER_THREAD_FACTORY;
   private static final String EVICTOR_THREAD_NAME_PREFIX = "RxCachedWorkerPoolEvictor";
   static final RxThreadFactory EVICTOR_THREAD_FACTORY;
   private static final String KEY_KEEP_ALIVE_TIME = "rx3.io-keep-alive-time";
   public static final long KEEP_ALIVE_TIME_DEFAULT = 60L;
   private static final long KEEP_ALIVE_TIME = Long.getLong("rx3.io-keep-alive-time", 60L);
   private static final TimeUnit KEEP_ALIVE_UNIT = TimeUnit.SECONDS;
   static final IoScheduler.ThreadWorker SHUTDOWN_THREAD_WORKER = new IoScheduler.ThreadWorker(new RxThreadFactory("RxCachedThreadSchedulerShutdown"));
   final ThreadFactory threadFactory;
   final AtomicReference<IoScheduler.CachedWorkerPool> pool;
   private static final String KEY_IO_PRIORITY = "rx3.io-priority";
   private static final String KEY_SCHEDULED_RELEASE = "rx3.io-scheduled-release";
   static boolean USE_SCHEDULED_RELEASE = Boolean.getBoolean("rx3.io-scheduled-release");
   static final IoScheduler.CachedWorkerPool NONE;

   public IoScheduler() {
      this(WORKER_THREAD_FACTORY);
   }

   public IoScheduler(ThreadFactory threadFactory) {
      this.threadFactory = threadFactory;
      this.pool = new AtomicReference<>(NONE);
      this.start();
   }

   @Override
   public void start() {
      IoScheduler.CachedWorkerPool update = new IoScheduler.CachedWorkerPool(KEEP_ALIVE_TIME, KEEP_ALIVE_UNIT, this.threadFactory);
      if (!this.pool.compareAndSet(NONE, update)) {
         update.shutdown();
      }
   }

   @Override
   public void shutdown() {
      IoScheduler.CachedWorkerPool curr = this.pool.getAndSet(NONE);
      if (curr != NONE) {
         curr.shutdown();
      }
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      return new IoScheduler.EventLoopWorker(this.pool.get());
   }

   public int size() {
      return this.pool.get().allWorkers.size();
   }

   static {
      SHUTDOWN_THREAD_WORKER.dispose();
      int priority = Math.max(1, Math.min(10, Integer.getInteger("rx3.io-priority", 5)));
      WORKER_THREAD_FACTORY = new RxThreadFactory("RxCachedThreadScheduler", priority);
      EVICTOR_THREAD_FACTORY = new RxThreadFactory("RxCachedWorkerPoolEvictor", priority);
      NONE = new IoScheduler.CachedWorkerPool(0L, null, WORKER_THREAD_FACTORY);
      NONE.shutdown();
   }

   static final class CachedWorkerPool implements Runnable {
      private final long keepAliveTime;
      private final ConcurrentLinkedQueue<IoScheduler.ThreadWorker> expiringWorkerQueue;
      final CompositeDisposable allWorkers;
      private final ScheduledExecutorService evictorService;
      private final Future<?> evictorTask;
      private final ThreadFactory threadFactory;

      CachedWorkerPool(long keepAliveTime, TimeUnit unit, ThreadFactory threadFactory) {
         this.keepAliveTime = unit != null ? unit.toNanos(keepAliveTime) : 0L;
         this.expiringWorkerQueue = new ConcurrentLinkedQueue<>();
         this.allWorkers = new CompositeDisposable();
         this.threadFactory = threadFactory;
         ScheduledExecutorService evictor = null;
         Future<?> task = null;
         if (unit != null) {
            evictor = Executors.newScheduledThreadPool(1, IoScheduler.EVICTOR_THREAD_FACTORY);
            task = evictor.scheduleWithFixedDelay(this, this.keepAliveTime, this.keepAliveTime, TimeUnit.NANOSECONDS);
         }

         this.evictorService = evictor;
         this.evictorTask = task;
      }

      @Override
      public void run() {
         evictExpiredWorkers(this.expiringWorkerQueue, this.allWorkers);
      }

      IoScheduler.ThreadWorker get() {
         if (this.allWorkers.isDisposed()) {
            return IoScheduler.SHUTDOWN_THREAD_WORKER;
         }

         while (!this.expiringWorkerQueue.isEmpty()) {
            IoScheduler.ThreadWorker threadWorker = this.expiringWorkerQueue.poll();
            if (threadWorker != null) {
               return threadWorker;
            }
         }

         IoScheduler.ThreadWorker w = new IoScheduler.ThreadWorker(this.threadFactory);
         this.allWorkers.add(w);
         return w;
      }

      void release(IoScheduler.ThreadWorker threadWorker) {
         threadWorker.setExpirationTime(now() + this.keepAliveTime);
         this.expiringWorkerQueue.offer(threadWorker);
      }

      static void evictExpiredWorkers(ConcurrentLinkedQueue<IoScheduler.ThreadWorker> expiringWorkerQueue, CompositeDisposable allWorkers) {
         if (!expiringWorkerQueue.isEmpty()) {
            long currentTimestamp = now();

            for (IoScheduler.ThreadWorker threadWorker : expiringWorkerQueue) {
               if (threadWorker.getExpirationTime() > currentTimestamp) {
                  break;
               }

               if (expiringWorkerQueue.remove(threadWorker)) {
                  allWorkers.remove(threadWorker);
               }
            }
         }
      }

      static long now() {
         return System.nanoTime();
      }

      void shutdown() {
         this.allWorkers.dispose();
         if (this.evictorTask != null) {
            this.evictorTask.cancel(true);
         }

         if (this.evictorService != null) {
            this.evictorService.shutdownNow();
         }
      }
   }

   static final class EventLoopWorker extends Scheduler.Worker implements Runnable {
      private final CompositeDisposable tasks;
      private final IoScheduler.CachedWorkerPool pool;
      private final IoScheduler.ThreadWorker threadWorker;
      final AtomicBoolean once = new AtomicBoolean();

      EventLoopWorker(IoScheduler.CachedWorkerPool pool) {
         this.pool = pool;
         this.tasks = new CompositeDisposable();
         this.threadWorker = pool.get();
      }

      @Override
      public void dispose() {
         if (this.once.compareAndSet(false, true)) {
            this.tasks.dispose();
            if (IoScheduler.USE_SCHEDULED_RELEASE) {
               this.threadWorker.scheduleActual(this, 0L, TimeUnit.NANOSECONDS, null);
            } else {
               this.pool.release(this.threadWorker);
            }
         }
      }

      @Override
      public void run() {
         this.pool.release(this.threadWorker);
      }

      @Override
      public boolean isDisposed() {
         return this.once.get();
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull Runnable action, long delayTime, @NonNull TimeUnit unit) {
         return this.tasks.isDisposed() ? EmptyDisposable.INSTANCE : this.threadWorker.scheduleActual(action, delayTime, unit, this.tasks);
      }
   }

   static final class ThreadWorker extends NewThreadWorker {
      long expirationTime = 0L;

      ThreadWorker(ThreadFactory threadFactory) {
         super(threadFactory);
      }

      public long getExpirationTime() {
         return this.expirationTime;
      }

      public void setExpirationTime(long expirationTime) {
         this.expirationTime = expirationTime;
      }
   }
}
