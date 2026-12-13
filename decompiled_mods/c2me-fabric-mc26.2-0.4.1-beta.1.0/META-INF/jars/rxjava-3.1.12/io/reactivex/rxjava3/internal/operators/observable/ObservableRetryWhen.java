package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.EmptyDisposable;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.HalfSerializer;
import io.reactivex.rxjava3.subjects.PublishSubject;
import io.reactivex.rxjava3.subjects.Subject;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableRetryWhen<T> extends AbstractObservableWithUpstream<T, T> {
   final Function<? super Observable<Throwable>, ? extends ObservableSource<?>> handler;

   public ObservableRetryWhen(ObservableSource<T> source, Function<? super Observable<Throwable>, ? extends ObservableSource<?>> handler) {
      super(source);
      this.handler = handler;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      Subject<Throwable> signaller = PublishSubject.<Throwable>create().toSerialized();

      ObservableSource<?> other;
      try {
         other = Objects.requireNonNull((ObservableSource<?>)this.handler.apply(signaller), "The handler returned a null ObservableSource");
      } catch (Throwable ex) {
         Exceptions.throwIfFatal(ex);
         EmptyDisposable.error(ex, observer);
         return;
      }

      ObservableRetryWhen.RepeatWhenObserver<T> parent = new ObservableRetryWhen.RepeatWhenObserver<>(observer, signaller, this.source);
      observer.onSubscribe(parent);
      other.subscribe(parent.inner);
      parent.subscribeNext();
   }

   static final class RepeatWhenObserver<T> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = 802743776666017014L;
      final Observer<? super T> downstream;
      final AtomicInteger wip;
      final AtomicThrowable error;
      final Subject<Throwable> signaller;
      final ObservableRetryWhen.RepeatWhenObserver<T>.InnerRepeatObserver inner;
      final AtomicReference<Disposable> upstream;
      final ObservableSource<T> source;
      volatile boolean active;

      RepeatWhenObserver(Observer<? super T> actual, Subject<Throwable> signaller, ObservableSource<T> source) {
         this.downstream = actual;
         this.signaller = signaller;
         this.source = source;
         this.wip = new AtomicInteger();
         this.error = new AtomicThrowable();
         this.inner = new ObservableRetryWhen.RepeatWhenObserver.InnerRepeatObserver();
         this.upstream = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         DisposableHelper.replace(this.upstream, d);
      }

      @Override
      public void onNext(T t) {
         HalfSerializer.onNext(this.downstream, t, this, this.error);
      }

      @Override
      public void onError(Throwable e) {
         DisposableHelper.replace(this.upstream, null);
         this.active = false;
         this.signaller.onNext(e);
      }

      @Override
      public void onComplete() {
         DisposableHelper.dispose(this.inner);
         HalfSerializer.onComplete(this.downstream, this, this.error);
      }

      @Override
      public boolean isDisposed() {
         return DisposableHelper.isDisposed(this.upstream.get());
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this.upstream);
         DisposableHelper.dispose(this.inner);
      }

      void innerNext() {
         this.subscribeNext();
      }

      void innerError(Throwable ex) {
         DisposableHelper.dispose(this.upstream);
         HalfSerializer.onError(this.downstream, ex, this, this.error);
      }

      void innerComplete() {
         DisposableHelper.dispose(this.upstream);
         HalfSerializer.onComplete(this.downstream, this, this.error);
      }

      void subscribeNext() {
         if (this.wip.getAndIncrement() == 0) {
            do {
               if (this.isDisposed()) {
                  return;
               }

               if (!this.active) {
                  this.active = true;
                  this.source.subscribe(this);
               }
            } while (this.wip.decrementAndGet() != 0);
         }
      }

      final class InnerRepeatObserver extends AtomicReference<Disposable> implements Observer<Object> {
         private static final long serialVersionUID = 3254781284376480842L;

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onNext(Object t) {
            RepeatWhenObserver.this.innerNext();
         }

         @Override
         public void onError(Throwable e) {
            RepeatWhenObserver.this.innerError(e);
         }

         @Override
         public void onComplete() {
            RepeatWhenObserver.this.innerComplete();
         }
      }
   }
}
