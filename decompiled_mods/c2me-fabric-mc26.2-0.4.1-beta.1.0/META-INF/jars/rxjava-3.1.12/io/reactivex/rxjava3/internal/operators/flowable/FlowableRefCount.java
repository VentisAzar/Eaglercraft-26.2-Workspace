package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.core.Scheduler;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.flowables.ConnectableFlowable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.SequentialDisposable;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableRefCount<T> extends Flowable<T> {
   final ConnectableFlowable<T> source;
   final int n;
   final long timeout;
   final TimeUnit unit;
   final Scheduler scheduler;
   FlowableRefCount.RefConnection connection;

   public FlowableRefCount(ConnectableFlowable<T> source) {
      this(source, 1, 0L, TimeUnit.NANOSECONDS, null);
   }

   public FlowableRefCount(ConnectableFlowable<T> source, int n, long timeout, TimeUnit unit, Scheduler scheduler) {
      this.source = source;
      this.n = n;
      this.timeout = timeout;
      this.unit = unit;
      this.scheduler = scheduler;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      boolean connect = false;
      FlowableRefCount.RefConnection conn;
      synchronized (this) {
         conn = this.connection;
         if (conn == null) {
            conn = new FlowableRefCount.RefConnection(this);
            this.connection = conn;
         }

         long c = conn.subscriberCount;
         if (c == 0L && conn.timer != null) {
            conn.timer.dispose();
         }

         conn.subscriberCount = c + 1L;
         if (!conn.connected && c + 1L == this.n) {
            connect = true;
            conn.connected = true;
         }
      }

      this.source.subscribe(new FlowableRefCount.RefCountSubscriber<>(s, this, conn));
      if (connect) {
         this.source.connect(conn);
      }
   }

   void cancel(FlowableRefCount.RefConnection rc) {
      SequentialDisposable sd;
      synchronized (this) {
         if (this.connection == null || this.connection != rc) {
            return;
         }

         long c = rc.subscriberCount - 1L;
         rc.subscriberCount = c;
         if (c != 0L || !rc.connected) {
            return;
         }

         if (this.timeout == 0L) {
            this.timeout(rc);
            return;
         }

         sd = new SequentialDisposable();
         rc.timer = sd;
      }

      sd.replace(this.scheduler.scheduleDirect(rc, this.timeout, this.unit));
   }

   void terminated(FlowableRefCount.RefConnection rc) {
      synchronized (this) {
         if (this.connection == rc) {
            if (rc.timer != null) {
               rc.timer.dispose();
               rc.timer = null;
            }

            if (--rc.subscriberCount == 0L) {
               this.connection = null;
               this.source.reset();
            }
         }
      }
   }

   void timeout(FlowableRefCount.RefConnection rc) {
      synchronized (this) {
         if (rc.subscriberCount == 0L && rc == this.connection) {
            this.connection = null;
            Disposable connectionObject = rc.get();
            DisposableHelper.dispose(rc);
            if (connectionObject == null) {
               rc.disconnectedEarly = true;
            } else {
               this.source.reset();
            }
         }
      }
   }

   static final class RefConnection extends AtomicReference<Disposable> implements Runnable, Consumer<Disposable> {
      private static final long serialVersionUID = -4552101107598366241L;
      final FlowableRefCount<?> parent;
      Disposable timer;
      long subscriberCount;
      boolean connected;
      boolean disconnectedEarly;

      RefConnection(FlowableRefCount<?> parent) {
         this.parent = parent;
      }

      @Override
      public void run() {
         this.parent.timeout(this);
      }

      public void accept(Disposable t) {
         DisposableHelper.replace(this, t);
         synchronized (this.parent) {
            if (this.disconnectedEarly) {
               this.parent.source.reset();
            }
         }
      }
   }

   static final class RefCountSubscriber<T> extends AtomicBoolean implements FlowableSubscriber<T>, Subscription {
      private static final long serialVersionUID = -7419642935409022375L;
      final Subscriber<? super T> downstream;
      final FlowableRefCount<T> parent;
      final FlowableRefCount.RefConnection connection;
      Subscription upstream;

      RefCountSubscriber(Subscriber<? super T> actual, FlowableRefCount<T> parent, FlowableRefCount.RefConnection connection) {
         this.downstream = actual;
         this.parent = parent;
         this.connection = connection;
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
      }

      public void onError(Throwable t) {
         if (this.compareAndSet(false, true)) {
            this.parent.terminated(this.connection);
            this.downstream.onError(t);
         } else {
            RxJavaPlugins.onError(t);
         }
      }

      public void onComplete() {
         if (this.compareAndSet(false, true)) {
            this.parent.terminated(this.connection);
            this.downstream.onComplete();
         }
      }

      public void request(long n) {
         this.upstream.request(n);
      }

      public void cancel() {
         this.upstream.cancel();
         if (this.compareAndSet(false, true)) {
            this.parent.cancel(this.connection);
         }
      }

      @Override
      public void onSubscribe(Subscription s) {
         if (SubscriptionHelper.validate(this.upstream, s)) {
            this.upstream = s;
            this.downstream.onSubscribe(this);
         }
      }
   }
}
