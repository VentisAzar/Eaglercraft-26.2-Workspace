package io.reactivex.rxjava3.internal.operators.mixed;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableSwitchMapSingle<T, R> extends Observable<R> {
   final Observable<T> source;
   final Function<? super T, ? extends SingleSource<? extends R>> mapper;
   final boolean delayErrors;

   public ObservableSwitchMapSingle(Observable<T> source, Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean delayErrors) {
      this.source = source;
      this.mapper = mapper;
      this.delayErrors = delayErrors;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      if (!ScalarXMapZHelper.tryAsSingle(this.source, this.mapper, observer)) {
         this.source.subscribe(new ObservableSwitchMapSingle.SwitchMapSingleMainObserver<>(observer, this.mapper, this.delayErrors));
      }
   }

   static final class SwitchMapSingleMainObserver<T, R> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -5402190102429853762L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends SingleSource<? extends R>> mapper;
      final boolean delayErrors;
      final AtomicThrowable errors;
      final AtomicReference<ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R>> inner;
      static final ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<Object> INNER_DISPOSED = new ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<>(
         null
      );
      Disposable upstream;
      volatile boolean done;
      volatile boolean cancelled;

      SwitchMapSingleMainObserver(Observer<? super R> downstream, Function<? super T, ? extends SingleSource<? extends R>> mapper, boolean delayErrors) {
         this.downstream = downstream;
         this.mapper = mapper;
         this.delayErrors = delayErrors;
         this.errors = new AtomicThrowable();
         this.inner = new AtomicReference<>();
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.validate(this.upstream, d)) {
            this.upstream = d;
            this.downstream.onSubscribe(this);
         }
      }

      @Override
      public void onNext(T t) {
         ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R> current = this.inner.get();
         if (current != null) {
            current.dispose();
         }

         SingleSource<? extends R> ss;
         try {
            ss = Objects.requireNonNull((SingleSource<? extends R>)this.mapper.apply(t), "The mapper returned a null SingleSource");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.upstream.dispose();
            this.inner.getAndSet((ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R>)INNER_DISPOSED);
            this.onError(ex);
            return;
         }

         ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R> observer = new ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<>(
            this
         );

         while (true) {
            current = this.inner.get();
            if (current == INNER_DISPOSED) {
               break;
            }

            if (this.inner.compareAndSet(current, observer)) {
               ss.subscribe(observer);
               break;
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.errors.tryAddThrowableOrReport(t)) {
            if (!this.delayErrors) {
               this.disposeInner();
            }

            this.done = true;
            this.drain();
         }
      }

      @Override
      public void onComplete() {
         this.done = true;
         this.drain();
      }

      void disposeInner() {
         ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R> current = this.inner
            .getAndSet((ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R>)INNER_DISPOSED);
         if (current != null && current != INNER_DISPOSED) {
            current.dispose();
         }
      }

      @Override
      public void dispose() {
         this.cancelled = true;
         this.upstream.dispose();
         this.disposeInner();
         this.errors.tryTerminateAndReport();
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void innerError(ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R> sender, Throwable ex) {
         if (this.inner.compareAndSet(sender, null)) {
            if (this.errors.tryAddThrowableOrReport(ex)) {
               if (!this.delayErrors) {
                  this.upstream.dispose();
                  this.disposeInner();
               }

               this.drain();
            }
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Observer<? super R> downstream = this.downstream;
            AtomicThrowable errors = this.errors;
            AtomicReference<ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R>> inner = this.inner;

            while (!this.cancelled) {
               if (errors.get() != null && !this.delayErrors) {
                  errors.tryTerminateConsumer(downstream);
                  return;
               }

               boolean d = this.done;
               ObservableSwitchMapSingle.SwitchMapSingleMainObserver.SwitchMapSingleObserver<R> current = inner.get();
               boolean empty = current == null;
               if (d && empty) {
                  errors.tryTerminateConsumer(downstream);
                  return;
               }

               if (!empty && current.item != null) {
                  inner.compareAndSet(current, null);
                  downstream.onNext(current.item);
               } else {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               }
            }
         }
      }

      static final class SwitchMapSingleObserver<R> extends AtomicReference<Disposable> implements SingleObserver<R> {
         private static final long serialVersionUID = 8042919737683345351L;
         final ObservableSwitchMapSingle.SwitchMapSingleMainObserver<?, R> parent;
         volatile R item;

         SwitchMapSingleObserver(ObservableSwitchMapSingle.SwitchMapSingleMainObserver<?, R> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Disposable d) {
            DisposableHelper.setOnce(this, d);
         }

         @Override
         public void onSuccess(R t) {
            this.item = t;
            this.parent.drain();
         }

         @Override
         public void onError(Throwable e) {
            this.parent.innerError(this, e);
         }

         void dispose() {
            DisposableHelper.dispose(this);
         }
      }
   }
}
