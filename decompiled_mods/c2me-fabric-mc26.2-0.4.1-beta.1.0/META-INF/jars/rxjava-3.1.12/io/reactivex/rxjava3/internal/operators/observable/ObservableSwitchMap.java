package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.operators.QueueDisposable;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableSwitchMap<T, R> extends AbstractObservableWithUpstream<T, R> {
   final Function<? super T, ? extends ObservableSource<? extends R>> mapper;
   final int bufferSize;
   final boolean delayErrors;

   public ObservableSwitchMap(
      ObservableSource<T> source, Function<? super T, ? extends ObservableSource<? extends R>> mapper, int bufferSize, boolean delayErrors
   ) {
      super(source);
      this.mapper = mapper;
      this.bufferSize = bufferSize;
      this.delayErrors = delayErrors;
   }

   @Override
   public void subscribeActual(Observer<? super R> t) {
      if (!ObservableScalarXMap.tryScalarXMapSubscribe(this.source, t, this.mapper)) {
         this.source.subscribe(new ObservableSwitchMap.SwitchMapObserver<>(t, this.mapper, this.bufferSize, this.delayErrors));
      }
   }

   static final class SwitchMapInnerObserver<T, R> extends AtomicReference<Disposable> implements Observer<R> {
      private static final long serialVersionUID = 3837284832786408377L;
      final ObservableSwitchMap.SwitchMapObserver<T, R> parent;
      final long index;
      final int bufferSize;
      volatile SimpleQueue<R> queue;
      volatile boolean done;

      SwitchMapInnerObserver(ObservableSwitchMap.SwitchMapObserver<T, R> parent, long index, int bufferSize) {
         this.parent = parent;
         this.index = index;
         this.bufferSize = bufferSize;
      }

      @Override
      public void onSubscribe(Disposable d) {
         if (DisposableHelper.setOnce(this, d)) {
            if (d instanceof QueueDisposable) {
               QueueDisposable<R> qd = (QueueDisposable<R>)d;
               int m = qd.requestFusion(7);
               if (m == 1) {
                  this.queue = qd;
                  this.done = true;
                  this.parent.drain();
                  return;
               }

               if (m == 2) {
                  this.queue = qd;
                  return;
               }
            }

            this.queue = new SpscLinkedArrayQueue(this.bufferSize);
         }
      }

      @Override
      public void onNext(R t) {
         SimpleQueue<R> q = this.queue;
         if (this.index == this.parent.unique && q != null) {
            if (t != null) {
               q.offer(t);
            }

            this.parent.drain();
         }
      }

      @Override
      public void onError(Throwable t) {
         this.parent.innerError(this, t);
      }

      @Override
      public void onComplete() {
         if (this.index == this.parent.unique) {
            this.done = true;
            this.parent.drain();
         }
      }

      public void cancel() {
         DisposableHelper.dispose(this);
      }
   }

   static final class SwitchMapObserver<T, R> extends AtomicInteger implements Observer<T>, Disposable {
      private static final long serialVersionUID = -3491074160481096299L;
      final Observer<? super R> downstream;
      final Function<? super T, ? extends ObservableSource<? extends R>> mapper;
      final int bufferSize;
      final boolean delayErrors;
      final AtomicThrowable errors;
      volatile boolean done;
      volatile boolean cancelled;
      Disposable upstream;
      final AtomicReference<ObservableSwitchMap.SwitchMapInnerObserver<T, R>> active = new AtomicReference<>();
      static final ObservableSwitchMap.SwitchMapInnerObserver<Object, Object> CANCELLED = new ObservableSwitchMap.SwitchMapInnerObserver<>(null, -1L, 1);
      volatile long unique;

      SwitchMapObserver(Observer<? super R> actual, Function<? super T, ? extends ObservableSource<? extends R>> mapper, int bufferSize, boolean delayErrors) {
         this.downstream = actual;
         this.mapper = mapper;
         this.bufferSize = bufferSize;
         this.delayErrors = delayErrors;
         this.errors = new AtomicThrowable();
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
         long c = this.unique + 1L;
         this.unique = c;
         ObservableSwitchMap.SwitchMapInnerObserver<T, R> inner = this.active.get();
         if (inner != null) {
            inner.cancel();
         }

         ObservableSource<? extends R> p;
         try {
            p = Objects.requireNonNull((ObservableSource<? extends R>)this.mapper.apply(t), "The ObservableSource returned is null");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.upstream.dispose();
            this.onError(e);
            return;
         }

         ObservableSwitchMap.SwitchMapInnerObserver<T, R> nextInner = new ObservableSwitchMap.SwitchMapInnerObserver<>(this, c, this.bufferSize);

         while (true) {
            inner = this.active.get();
            if (inner == CANCELLED) {
               break;
            }

            if (this.active.compareAndSet(inner, nextInner)) {
               p.subscribe(nextInner);
               break;
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (!this.done && this.errors.tryAddThrowable(t)) {
            if (!this.delayErrors) {
               this.disposeInner();
            }

            this.done = true;
            this.drain();
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            this.done = true;
            this.drain();
         }
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.upstream.dispose();
            this.disposeInner();
            this.errors.tryTerminateAndReport();
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void disposeInner() {
         ObservableSwitchMap.SwitchMapInnerObserver<T, R> a = this.active.getAndSet((ObservableSwitchMap.SwitchMapInnerObserver<T, R>)CANCELLED);
         if (a != null) {
            a.cancel();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            Observer<? super R> a = this.downstream;
            AtomicReference<ObservableSwitchMap.SwitchMapInnerObserver<T, R>> active = this.active;
            boolean delayErrors = this.delayErrors;
            int missing = 1;

            do {
               boolean retry;
               label104:
               do {
                  if (this.cancelled) {
                     return;
                  }

                  if (this.done) {
                     boolean empty = active.get() == null;
                     if (delayErrors) {
                        if (empty) {
                           Throwable ex = this.errors.get();
                           if (ex != null) {
                              a.onError(ex);
                           } else {
                              a.onComplete();
                           }

                           return;
                        }
                     } else {
                        Throwable ex = this.errors.get();
                        if (ex != null) {
                           this.errors.tryTerminateConsumer(a);
                           return;
                        }

                        if (empty) {
                           a.onComplete();
                           return;
                        }
                     }
                  }

                  ObservableSwitchMap.SwitchMapInnerObserver<T, R> inner = active.get();
                  if (inner == null) {
                     break;
                  }

                  SimpleQueue<R> q = inner.queue;
                  if (q == null) {
                     break;
                  }

                  retry = false;

                  while (!this.cancelled) {
                     if (inner != active.get()) {
                        retry = true;
                        continue label104;
                     }

                     if (!delayErrors) {
                        Throwable ex = this.errors.get();
                        if (ex != null) {
                           this.errors.tryTerminateConsumer(a);
                           return;
                        }
                     }

                     boolean d = inner.done;

                     R v;
                     try {
                        v = q.poll();
                     } catch (Throwable ex) {
                        Exceptions.throwIfFatal(ex);
                        this.errors.tryAddThrowableOrReport(ex);
                        active.compareAndSet(inner, null);
                        if (!delayErrors) {
                           this.disposeInner();
                           this.upstream.dispose();
                           this.done = true;
                        } else {
                           inner.cancel();
                        }

                        v = null;
                        retry = true;
                     }

                     boolean empty = v == null;
                     if (d && empty) {
                        active.compareAndSet(inner, null);
                        retry = true;
                        continue label104;
                     }

                     if (empty) {
                        continue label104;
                     }

                     a.onNext(v);
                  }

                  return;
               } while (retry);

               missing = this.addAndGet(-missing);
            } while (missing != 0);
         }
      }

      void innerError(ObservableSwitchMap.SwitchMapInnerObserver<T, R> inner, Throwable ex) {
         if (inner.index == this.unique && this.errors.tryAddThrowable(ex)) {
            if (!this.delayErrors) {
               this.upstream.dispose();
               this.done = true;
            }

            inner.done = true;
            this.drain();
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      static {
         CANCELLED.cancel();
      }
   }
}
