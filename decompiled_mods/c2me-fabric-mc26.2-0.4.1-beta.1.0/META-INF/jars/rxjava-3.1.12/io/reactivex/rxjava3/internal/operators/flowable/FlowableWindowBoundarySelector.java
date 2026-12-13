package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.queue.MpscLinkedQueue;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.AtomicThrowable;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SimplePlainQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.processors.UnicastProcessor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableWindowBoundarySelector<T, B, V> extends AbstractFlowableWithUpstream<T, Flowable<T>> {
   final Publisher<B> open;
   final Function<? super B, ? extends Publisher<V>> closingIndicator;
   final int bufferSize;

   public FlowableWindowBoundarySelector(Flowable<T> source, Publisher<B> open, Function<? super B, ? extends Publisher<V>> closingIndicator, int bufferSize) {
      super(source);
      this.open = open;
      this.closingIndicator = closingIndicator;
      this.bufferSize = bufferSize;
   }

   @Override
   protected void subscribeActual(Subscriber<? super Flowable<T>> s) {
      this.source.subscribe(new FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber<>(s, this.open, this.closingIndicator, this.bufferSize));
   }

   static final class WindowBoundaryMainSubscriber<T, B, V> extends AtomicInteger implements FlowableSubscriber<T>, Subscription, Runnable {
      private static final long serialVersionUID = 8646217640096099753L;
      final Subscriber<? super Flowable<T>> downstream;
      final Publisher<B> open;
      final Function<? super B, ? extends Publisher<V>> closingIndicator;
      final int bufferSize;
      final CompositeDisposable resources;
      final FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowStartSubscriber<B> startSubscriber;
      final List<UnicastProcessor<T>> windows;
      final SimplePlainQueue<Object> queue;
      final AtomicLong windowCount;
      final AtomicBoolean downstreamCancelled;
      final AtomicLong requested;
      long emitted;
      volatile boolean upstreamCanceled;
      volatile boolean upstreamDone;
      volatile boolean openDone;
      final AtomicThrowable error;
      Subscription upstream;

      WindowBoundaryMainSubscriber(
         Subscriber<? super Flowable<T>> actual, Publisher<B> open, Function<? super B, ? extends Publisher<V>> closingIndicator, int bufferSize
      ) {
         this.downstream = actual;
         this.queue = new MpscLinkedQueue<>();
         this.open = open;
         this.closingIndicator = closingIndicator;
         this.bufferSize = bufferSize;
         this.resources = new CompositeDisposable();
         this.windows = new ArrayList<>();
         this.windowCount = new AtomicLong(1L);
         this.downstreamCancelled = new AtomicBoolean();
         this.error = new AtomicThrowable();
         this.startSubscriber = new FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowStartSubscriber<>(this);
         this.requested = new AtomicLong();
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
            this.open.subscribe(this.startSubscriber);
            s.request(Long.MAX_VALUE);
         }
      }

      public void onNext(T t) {
         this.queue.offer(t);
         this.drain();
      }

      public void onError(Throwable t) {
         this.startSubscriber.cancel();
         this.resources.dispose();
         if (this.error.tryAddThrowableOrReport(t)) {
            this.upstreamDone = true;
            this.drain();
         }
      }

      public void onComplete() {
         this.startSubscriber.cancel();
         this.resources.dispose();
         this.upstreamDone = true;
         this.drain();
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
         }
      }

      public void cancel() {
         if (this.downstreamCancelled.compareAndSet(false, true)) {
            if (this.windowCount.decrementAndGet() == 0L) {
               this.upstream.cancel();
               this.startSubscriber.cancel();
               this.resources.dispose();
               this.error.tryTerminateAndReport();
               this.upstreamCanceled = true;
               this.drain();
            } else {
               this.startSubscriber.cancel();
            }
         }
      }

      @Override
      public void run() {
         if (this.windowCount.decrementAndGet() == 0L) {
            this.upstream.cancel();
            this.startSubscriber.cancel();
            this.resources.dispose();
            this.error.tryTerminateAndReport();
            this.upstreamCanceled = true;
            this.drain();
         }
      }

      void open(B startValue) {
         this.queue.offer(new FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowStartItem(startValue));
         this.drain();
      }

      void openError(Throwable t) {
         this.upstream.cancel();
         this.resources.dispose();
         if (this.error.tryAddThrowableOrReport(t)) {
            this.upstreamDone = true;
            this.drain();
         }
      }

      void openComplete() {
         this.openDone = true;
         this.drain();
      }

      void close(FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowEndSubscriberIntercept<T, V> what) {
         this.queue.offer(what);
         this.drain();
      }

      void closeError(Throwable t) {
         this.upstream.cancel();
         this.startSubscriber.cancel();
         this.resources.dispose();
         if (this.error.tryAddThrowableOrReport(t)) {
            this.upstreamDone = true;
            this.drain();
         }
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            Subscriber<? super Flowable<T>> downstream = this.downstream;
            SimplePlainQueue<Object> queue = this.queue;
            List<UnicastProcessor<T>> windows = this.windows;

            label79:
            while (true) {
               if (this.upstreamCanceled) {
                  queue.clear();
                  windows.clear();
               } else {
                  boolean isDone = this.upstreamDone;
                  Object o = queue.poll();
                  boolean isEmpty = o == null;
                  if (isDone && (isEmpty || this.error.get() != null)) {
                     this.terminateDownstream(downstream);
                     this.upstreamCanceled = true;
                     continue;
                  }

                  if (!isEmpty) {
                     if (o instanceof FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowStartItem) {
                        if (this.downstreamCancelled.get()) {
                           continue;
                        }

                        long emitted = this.emitted;
                        if (this.requested.get() != emitted) {
                           this.emitted = ++emitted;
                           B startItem = ((FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowStartItem)o).item;

                           Publisher<V> endSource;
                           try {
                              endSource = Objects.requireNonNull(
                                 (Publisher<V>)this.closingIndicator.apply(startItem), "The closingIndicator returned a null Publisher"
                              );
                           } catch (Throwable ex) {
                              Exceptions.throwIfFatal(ex);
                              this.upstream.cancel();
                              this.startSubscriber.cancel();
                              this.resources.dispose();
                              Exceptions.throwIfFatal(ex);
                              this.error.tryAddThrowableOrReport(ex);
                              this.upstreamDone = true;
                              continue;
                           }

                           this.windowCount.getAndIncrement();
                           UnicastProcessor<T> newWindow = UnicastProcessor.create(this.bufferSize, this);
                           FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowEndSubscriberIntercept<T, V> endSubscriber = new FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowEndSubscriberIntercept<>(
                              this, newWindow
                           );
                           downstream.onNext(endSubscriber);
                           if (endSubscriber.tryAbandon()) {
                              newWindow.onComplete();
                           } else {
                              windows.add(newWindow);
                              this.resources.add(endSubscriber);
                              endSource.subscribe(endSubscriber);
                           }
                           continue;
                        }

                        this.upstream.cancel();
                        this.startSubscriber.cancel();
                        this.resources.dispose();
                        this.error.tryAddThrowableOrReport(FlowableWindowTimed.missingBackpressureMessage(emitted));
                        this.upstreamDone = true;
                        continue;
                     }

                     if (o instanceof FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowEndSubscriberIntercept) {
                        UnicastProcessor<T> w = ((FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber.WindowEndSubscriberIntercept)o).window;
                        windows.remove(w);
                        this.resources.delete((Disposable)o);
                        w.onComplete();
                        continue;
                     }

                     T item = (T)o;
                     Iterator var9 = windows.iterator();

                     while (true) {
                        if (!var9.hasNext()) {
                           continue label79;
                        }

                        UnicastProcessor<T> w = (UnicastProcessor<T>)var9.next();
                        w.onNext(item);
                     }
                  }

                  if (this.openDone && windows.size() == 0) {
                     this.upstream.cancel();
                     this.startSubscriber.cancel();
                     this.resources.dispose();
                     this.terminateDownstream(downstream);
                     this.upstreamCanceled = true;
                     continue;
                  }
               }

               missed = this.addAndGet(-missed);
               if (missed == 0) {
                  return;
               }
            }
         }
      }

      void terminateDownstream(Subscriber<?> downstream) {
         Throwable ex = this.error.terminate();
         if (ex == null) {
            for (UnicastProcessor<T> w : this.windows) {
               w.onComplete();
            }

            downstream.onComplete();
         } else if (ex != ExceptionHelper.TERMINATED) {
            for (UnicastProcessor<T> w : this.windows) {
               w.onError(ex);
            }

            downstream.onError(ex);
         }
      }

      static final class WindowEndSubscriberIntercept<T, V> extends Flowable<T> implements FlowableSubscriber<V>, Disposable {
         final FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber<T, ?, V> parent;
         final UnicastProcessor<T> window;
         final AtomicReference<Subscription> upstream;
         final AtomicBoolean once;

         WindowEndSubscriberIntercept(FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber<T, ?, V> parent, UnicastProcessor<T> window) {
            this.parent = parent;
            this.window = window;
            this.upstream = new AtomicReference<>();
            this.once = new AtomicBoolean();
         }

         @Override
         public void onSubscribe(Subscription s) {
            if (SubscriptionHelper.setOnce(this.upstream, s)) {
               s.request(Long.MAX_VALUE);
            }
         }

         public void onNext(V t) {
            if (SubscriptionHelper.cancel(this.upstream)) {
               this.parent.close(this);
            }
         }

         public void onError(Throwable t) {
            if (this.isDisposed()) {
               RxJavaPlugins.onError(t);
            } else {
               this.parent.closeError(t);
            }
         }

         public void onComplete() {
            this.parent.close(this);
         }

         @Override
         public void dispose() {
            SubscriptionHelper.cancel(this.upstream);
         }

         @Override
         public boolean isDisposed() {
            return this.upstream.get() == SubscriptionHelper.CANCELLED;
         }

         @Override
         protected void subscribeActual(Subscriber<? super T> s) {
            this.window.subscribe(s);
            this.once.set(true);
         }

         boolean tryAbandon() {
            return !this.once.get() && this.once.compareAndSet(false, true);
         }
      }

      static final class WindowStartItem<B> {
         final B item;

         WindowStartItem(B item) {
            this.item = item;
         }
      }

      static final class WindowStartSubscriber<B> extends AtomicReference<Subscription> implements FlowableSubscriber<B> {
         private static final long serialVersionUID = -3326496781427702834L;
         final FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber<?, B, ?> parent;

         WindowStartSubscriber(FlowableWindowBoundarySelector.WindowBoundaryMainSubscriber<?, B, ?> parent) {
            this.parent = parent;
         }

         @Override
         public void onSubscribe(Subscription s) {
            if (SubscriptionHelper.setOnce(this, s)) {
               s.request(Long.MAX_VALUE);
            }
         }

         public void onNext(B t) {
            this.parent.open(t);
         }

         public void onError(Throwable t) {
            this.parent.openError(t);
         }

         public void onComplete() {
            this.parent.openComplete();
         }

         void cancel() {
            SubscriptionHelper.cancel(this);
         }
      }
   }
}
