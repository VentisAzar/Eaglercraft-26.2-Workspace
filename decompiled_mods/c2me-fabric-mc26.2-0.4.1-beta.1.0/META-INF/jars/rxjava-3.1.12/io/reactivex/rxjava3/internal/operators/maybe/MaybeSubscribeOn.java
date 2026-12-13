package io.reactivex.rxjava3.internal.operators.maybe;

import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.MaybeSource;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import java.util.concurrent.atomic.AtomicReference;

public final class MaybeSubscribeOn<T> extends AbstractMaybeWithUpstream<T, T> {
   final Scheduler scheduler;

   public MaybeSubscribeOn(MaybeSource<T> source, Scheduler scheduler) {
      super(source);
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(MaybeObserver<? super T> observer) {
      MaybeSubscribeOn.SubscribeOnMaybeObserver<T> parent = new MaybeSubscribeOn.SubscribeOnMaybeObserver<>(observer);
      observer.onSubscribe(parent);
      parent.task.replace(this.scheduler.scheduleDirect(new MaybeSubscribeOn.SubscribeTask<>(parent, this.source)));
   }

   static final class SubscribeOnMaybeObserver<T> extends AtomicReference<Disposable> implements MaybeObserver<T>, Disposable {
      final SequentialDisposable task;
      private static final long serialVersionUID = 8571289934935992137L;
      final MaybeObserver<? super T> downstream;

      SubscribeOnMaybeObserver(MaybeObserver<? super T> downstream) {
         this.downstream = downstream;
         this.task = new SequentialDisposable();
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
         this.task.dispose();
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.get());
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.setOnce(this, d);
      }

      @Override
      public void onSuccess(T value) {
         this.downstream.onSuccess(value);
      }

      @Override
      public void onError(Throwable e) {
         this.downstream.onError(e);
      }

      @Override
      public void onComplete() {
         this.downstream.onComplete();
      }
   }

   static final class SubscribeTask<T> implements Runnable {
      final MaybeObserver<? super T> observer;
      final MaybeSource<T> source;

      SubscribeTask(MaybeObserver<? super T> observer, MaybeSource<T> source) {
         this.observer = observer;
         this.source = source;
      }

      @Override
      public void run() {
         this.source.subscribe(this.observer);
      }
   }
}
