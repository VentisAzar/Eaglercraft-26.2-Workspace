package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.functions.Functions;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicReference;

final class InstantPeriodicTask implements Callable<Void>, Disposable {
   final Runnable task;
   final AtomicReference<Future<?>> rest;
   final AtomicReference<Future<?>> first;
   final ExecutorService executor;
   Thread runner;
   static final FutureTask<Void> CANCELLED = new FutureTask<>(Functions.EMPTY_RUNNABLE, null);

   InstantPeriodicTask(Runnable task, ExecutorService executor) {
      this.task = task;
      this.first = new AtomicReference<>();
      this.rest = new AtomicReference<>();
      this.executor = executor;
   }

   public Void call() {
      this.runner = Thread.currentThread();

      try {
         this.task.run();
         this.runner = null;
         this.setRest(this.executor.submit(this));
         return null;
      } catch (Throwable ex) {
         this.runner = null;
         RxJavaPlugins.onError(ex);
         throw ex;
      }
   }

   @Override
   public void dispose() {
      Future<?> current = this.first.getAndSet(CANCELLED);
      if (current != null && current != CANCELLED) {
         current.cancel(this.runner != Thread.currentThread());
      }

      current = this.rest.getAndSet(CANCELLED);
      if (current != null && current != CANCELLED) {
         current.cancel(this.runner != Thread.currentThread());
      }
   }

   @Override
   public boolean isDisposed() {
      return this.first.get() == CANCELLED;
   }

   void setFirst(Future<?> f) {
      Future<?> current;
      do {
         current = this.first.get();
         if (current == CANCELLED) {
            f.cancel(this.runner != Thread.currentThread());
            return;
         }
      } while (!this.first.compareAndSet(current, f));
   }

   void setRest(Future<?> f) {
      Future<?> current;
      do {
         current = this.rest.get();
         if (current == CANCELLED) {
            f.cancel(this.runner != Thread.currentThread());
            return;
         }
      } while (!this.rest.compareAndSet(current, f));
   }
}
