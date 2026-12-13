package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.processors.FlowableProcessor;
import io.reactivex.rxjava3.processors.UnicastProcessor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class SchedulerWhen extends Scheduler implements Disposable {
   private final Scheduler actualScheduler;
   private final FlowableProcessor<Flowable<Completable>> workerProcessor;
   private Disposable disposable;
   static final Disposable SUBSCRIBED = new SchedulerWhen.SubscribedDisposable();
   static final Disposable DISPOSED = Disposable.disposed();

   public SchedulerWhen(Function<Flowable<Flowable<Completable>>, Completable> combine, Scheduler actualScheduler) {
      this.actualScheduler = actualScheduler;
      this.workerProcessor = UnicastProcessor.<Flowable<Completable>>create().toSerialized();

      try {
         this.disposable = combine.apply(this.workerProcessor).subscribe();
      } catch (Throwable e) {
         throw ExceptionHelper.wrapOrThrow(e);
      }
   }

   @Override
   public void dispose() {
      this.disposable.dispose();
   }

   @Override
   public boolean isDisposed() {
      return this.disposable.isDisposed();
   }

   @NonNull
   @Override
   public Scheduler.Worker createWorker() {
      Scheduler.Worker actualWorker = this.actualScheduler.createWorker();
      FlowableProcessor<SchedulerWhen.ScheduledAction> actionProcessor = UnicastProcessor.<SchedulerWhen.ScheduledAction>create().toSerialized();
      Flowable<Completable> actions = actionProcessor.map(new SchedulerWhen.CreateWorkerFunction(actualWorker));
      Scheduler.Worker worker = new SchedulerWhen.QueueWorker(actionProcessor, actualWorker);
      this.workerProcessor.onNext(actions);
      return worker;
   }

   static final class CreateWorkerFunction implements Function<SchedulerWhen.ScheduledAction, Completable> {
      final Scheduler.Worker actualWorker;

      CreateWorkerFunction(Scheduler.Worker actualWorker) {
         this.actualWorker = actualWorker;
      }

      public Completable apply(final SchedulerWhen.ScheduledAction action) {
         return new SchedulerWhen.CreateWorkerFunction.WorkerCompletable(action);
      }

      final class WorkerCompletable extends Completable {
         final SchedulerWhen.ScheduledAction action;

         WorkerCompletable(SchedulerWhen.ScheduledAction action) {
            this.action = action;
         }

         @Override
         protected void subscribeActual(CompletableObserver actionCompletable) {
            actionCompletable.onSubscribe(this.action);
            this.action.call(CreateWorkerFunction.this.actualWorker, actionCompletable);
         }
      }
   }

   static class DelayedAction extends SchedulerWhen.ScheduledAction {
      private final Runnable action;
      private final long delayTime;
      private final TimeUnit unit;

      DelayedAction(Runnable action, long delayTime, TimeUnit unit) {
         this.action = action;
         this.delayTime = delayTime;
         this.unit = unit;
      }

      @Override
      protected Disposable callActual(Scheduler.Worker actualWorker, CompletableObserver actionCompletable) {
         return actualWorker.schedule(new SchedulerWhen.OnCompletedAction(this.action, actionCompletable), this.delayTime, this.unit);
      }
   }

   static class ImmediateAction extends SchedulerWhen.ScheduledAction {
      private final Runnable action;

      ImmediateAction(Runnable action) {
         this.action = action;
      }

      @Override
      protected Disposable callActual(Scheduler.Worker actualWorker, CompletableObserver actionCompletable) {
         return actualWorker.schedule(new SchedulerWhen.OnCompletedAction(this.action, actionCompletable));
      }
   }

   static class OnCompletedAction implements Runnable {
      final CompletableObserver actionCompletable;
      final Runnable action;

      OnCompletedAction(Runnable action, CompletableObserver actionCompletable) {
         this.action = action;
         this.actionCompletable = actionCompletable;
      }

      @Override
      public void run() {
         try {
            this.action.run();
         } finally {
            this.actionCompletable.onComplete();
         }
      }
   }

   static final class QueueWorker extends Scheduler.Worker {
      private final AtomicBoolean unsubscribed;
      private final FlowableProcessor<SchedulerWhen.ScheduledAction> actionProcessor;
      private final Scheduler.Worker actualWorker;

      QueueWorker(FlowableProcessor<SchedulerWhen.ScheduledAction> actionProcessor, Scheduler.Worker actualWorker) {
         this.actionProcessor = actionProcessor;
         this.actualWorker = actualWorker;
         this.unsubscribed = new AtomicBoolean();
      }

      @Override
      public void dispose() {
         if (this.unsubscribed.compareAndSet(false, true)) {
            this.actionProcessor.onComplete();
            this.actualWorker.dispose();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.unsubscribed.get();
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull final Runnable action, final long delayTime, @NonNull final TimeUnit unit) {
         SchedulerWhen.DelayedAction delayedAction = new SchedulerWhen.DelayedAction(action, delayTime, unit);
         this.actionProcessor.onNext(delayedAction);
         return delayedAction;
      }

      @NonNull
      @Override
      public Disposable schedule(@NonNull final Runnable action) {
         SchedulerWhen.ImmediateAction immediateAction = new SchedulerWhen.ImmediateAction(action);
         this.actionProcessor.onNext(immediateAction);
         return immediateAction;
      }
   }

   abstract static class ScheduledAction extends AtomicReference<Disposable> implements Disposable {
      ScheduledAction() {
         super(SchedulerWhen.SUBSCRIBED);
      }

      void call(Scheduler.Worker actualWorker, CompletableObserver actionCompletable) {
         Disposable oldState = this.get();
         if (oldState != SchedulerWhen.DISPOSED) {
            if (oldState == SchedulerWhen.SUBSCRIBED) {
               Disposable newState = this.callActual(actualWorker, actionCompletable);
               if (!this.compareAndSet(SchedulerWhen.SUBSCRIBED, newState)) {
                  newState.dispose();
               }
            }
         }
      }

      protected abstract Disposable callActual(Scheduler.Worker actualWorker, CompletableObserver actionCompletable);

      @Override
      public boolean isDisposed() {
         return this.get().isDisposed();
      }

      @Override
      public void dispose() {
         this.getAndSet(SchedulerWhen.DISPOSED).dispose();
      }
   }

   static final class SubscribedDisposable implements Disposable {
      @Override
      public void dispose() {
      }

      @Override
      public boolean isDisposed() {
         return false;
      }
   }
}
