package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.exceptions.MissingBackpressureException;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.BackpressureHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SimpleQueue;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.processors.UnicastProcessor;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class FlowableGroupJoin<TLeft, TRight, TLeftEnd, TRightEnd, R> extends AbstractFlowableWithUpstream<TLeft, R> {
   final Publisher<? extends TRight> other;
   final Function<? super TLeft, ? extends Publisher<TLeftEnd>> leftEnd;
   final Function<? super TRight, ? extends Publisher<TRightEnd>> rightEnd;
   final BiFunction<? super TLeft, ? super Flowable<TRight>, ? extends R> resultSelector;

   public FlowableGroupJoin(
      Flowable<TLeft> source,
      Publisher<? extends TRight> other,
      Function<? super TLeft, ? extends Publisher<TLeftEnd>> leftEnd,
      Function<? super TRight, ? extends Publisher<TRightEnd>> rightEnd,
      BiFunction<? super TLeft, ? super Flowable<TRight>, ? extends R> resultSelector
   ) {
      super(source);
      this.other = other;
      this.leftEnd = leftEnd;
      this.rightEnd = rightEnd;
      this.resultSelector = resultSelector;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      FlowableGroupJoin.GroupJoinSubscription<TLeft, TRight, TLeftEnd, TRightEnd, R> parent = new FlowableGroupJoin.GroupJoinSubscription<>(
         s, this.leftEnd, this.rightEnd, this.resultSelector
      );
      s.onSubscribe(parent);
      FlowableGroupJoin.LeftRightSubscriber left = new FlowableGroupJoin.LeftRightSubscriber(parent, true);
      parent.disposables.add(left);
      FlowableGroupJoin.LeftRightSubscriber right = new FlowableGroupJoin.LeftRightSubscriber(parent, false);
      parent.disposables.add(right);
      this.source.subscribe(left);
      this.other.subscribe(right);
   }

   static final class GroupJoinSubscription<TLeft, TRight, TLeftEnd, TRightEnd, R> extends AtomicInteger implements Subscription, FlowableGroupJoin.JoinSupport {
      private static final long serialVersionUID = -6071216598687999801L;
      final Subscriber<? super R> downstream;
      final AtomicLong requested;
      final SpscLinkedArrayQueue<Object> queue;
      final CompositeDisposable disposables;
      final Map<Integer, UnicastProcessor<TRight>> lefts;
      final Map<Integer, TRight> rights;
      final AtomicReference<Throwable> error;
      final Function<? super TLeft, ? extends Publisher<TLeftEnd>> leftEnd;
      final Function<? super TRight, ? extends Publisher<TRightEnd>> rightEnd;
      final BiFunction<? super TLeft, ? super Flowable<TRight>, ? extends R> resultSelector;
      final AtomicInteger active;
      int leftIndex;
      int rightIndex;
      volatile boolean cancelled;
      static final Integer LEFT_VALUE = 1;
      static final Integer RIGHT_VALUE = 2;
      static final Integer LEFT_CLOSE = 3;
      static final Integer RIGHT_CLOSE = 4;

      GroupJoinSubscription(
         Subscriber<? super R> actual,
         Function<? super TLeft, ? extends Publisher<TLeftEnd>> leftEnd,
         Function<? super TRight, ? extends Publisher<TRightEnd>> rightEnd,
         BiFunction<? super TLeft, ? super Flowable<TRight>, ? extends R> resultSelector
      ) {
         this.downstream = actual;
         this.requested = new AtomicLong();
         this.disposables = new CompositeDisposable();
         this.queue = new SpscLinkedArrayQueue<>(Flowable.bufferSize());
         this.lefts = new LinkedHashMap<>();
         this.rights = new LinkedHashMap<>();
         this.error = new AtomicReference<>();
         this.leftEnd = leftEnd;
         this.rightEnd = rightEnd;
         this.resultSelector = resultSelector;
         this.active = new AtomicInteger(2);
      }

      public void request(long n) {
         if (SubscriptionHelper.validate(n)) {
            BackpressureHelper.add(this.requested, n);
         }
      }

      public void cancel() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.cancelAll();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      void cancelAll() {
         this.disposables.dispose();
      }

      void errorAll(Subscriber<?> a) {
         Throwable ex = ExceptionHelper.terminate(this.error);

         for (UnicastProcessor<TRight> up : this.lefts.values()) {
            up.onError(ex);
         }

         this.lefts.clear();
         this.rights.clear();
         a.onError(ex);
      }

      void fail(Throwable exc, Subscriber<?> a, SimpleQueue<?> q) {
         Exceptions.throwIfFatal(exc);
         ExceptionHelper.addThrowable(this.error, exc);
         q.clear();
         this.cancelAll();
         this.errorAll(a);
      }

      void drain() {
         if (this.getAndIncrement() == 0) {
            int missed = 1;
            SpscLinkedArrayQueue<Object> q = this.queue;
            Subscriber<? super R> a = this.downstream;

            while (!this.cancelled) {
               Throwable ex = this.error.get();
               if (ex != null) {
                  q.clear();
                  this.cancelAll();
                  this.errorAll(a);
                  return;
               }

               boolean d = this.active.get() == 0;
               Integer mode = (Integer)q.poll();
               boolean empty = mode == null;
               if (d && empty) {
                  for (UnicastProcessor<?> up : this.lefts.values()) {
                     up.onComplete();
                  }

                  this.lefts.clear();
                  this.rights.clear();
                  this.disposables.dispose();
                  a.onComplete();
                  return;
               }

               if (empty) {
                  missed = this.addAndGet(-missed);
                  if (missed == 0) {
                     return;
                  }
               } else {
                  Object val = q.poll();
                  if (mode == LEFT_VALUE) {
                     TLeft left = (TLeft)val;
                     UnicastProcessor<TRight> up = UnicastProcessor.create();
                     int idx = this.leftIndex++;
                     this.lefts.put(idx, up);

                     Publisher<TLeftEnd> p;
                     try {
                        p = Objects.requireNonNull((Publisher<TLeftEnd>)this.leftEnd.apply(left), "The leftEnd returned a null Publisher");
                     } catch (Throwable exc) {
                        this.fail(exc, a, q);
                        return;
                     }

                     FlowableGroupJoin.LeftRightEndSubscriber end = new FlowableGroupJoin.LeftRightEndSubscriber(this, true, idx);
                     this.disposables.add(end);
                     p.subscribe(end);
                     ex = this.error.get();
                     if (ex != null) {
                        q.clear();
                        this.cancelAll();
                        this.errorAll(a);
                        return;
                     }

                     R w;
                     try {
                        w = Objects.requireNonNull((R)this.resultSelector.apply(left, up), "The resultSelector returned a null value");
                     } catch (Throwable exc) {
                        this.fail(exc, a, q);
                        return;
                     }

                     if (this.requested.get() == 0L) {
                        this.fail(MissingBackpressureException.createDefault(), a, q);
                        return;
                     }

                     a.onNext(w);
                     BackpressureHelper.produced(this.requested, 1L);

                     for (TRight right : this.rights.values()) {
                        up.onNext(right);
                     }
                  } else if (mode == RIGHT_VALUE) {
                     TRight right = (TRight)val;
                     int idx = this.rightIndex++;
                     this.rights.put(idx, right);

                     Publisher<TRightEnd> p;
                     try {
                        p = Objects.requireNonNull((Publisher<TRightEnd>)this.rightEnd.apply(right), "The rightEnd returned a null Publisher");
                     } catch (Throwable exc) {
                        this.fail(exc, a, q);
                        return;
                     }

                     FlowableGroupJoin.LeftRightEndSubscriber end = new FlowableGroupJoin.LeftRightEndSubscriber(this, false, idx);
                     this.disposables.add(end);
                     p.subscribe(end);
                     ex = this.error.get();
                     if (ex != null) {
                        q.clear();
                        this.cancelAll();
                        this.errorAll(a);
                        return;
                     }

                     for (UnicastProcessor<TRight> up : this.lefts.values()) {
                        up.onNext(right);
                     }
                  } else if (mode == LEFT_CLOSE) {
                     FlowableGroupJoin.LeftRightEndSubscriber end = (FlowableGroupJoin.LeftRightEndSubscriber)val;
                     UnicastProcessor<TRight> up = this.lefts.remove(end.index);
                     this.disposables.remove(end);
                     if (up != null) {
                        up.onComplete();
                     }
                  } else {
                     FlowableGroupJoin.LeftRightEndSubscriber end = (FlowableGroupJoin.LeftRightEndSubscriber)val;
                     this.rights.remove(end.index);
                     this.disposables.remove(end);
                  }
               }
            }

            q.clear();
         }
      }

      @Override
      public void innerError(Throwable ex) {
         if (ExceptionHelper.addThrowable(this.error, ex)) {
            this.active.decrementAndGet();
            this.drain();
         } else {
            RxJavaPlugins.onError(ex);
         }
      }

      @Override
      public void innerComplete(FlowableGroupJoin.LeftRightSubscriber sender) {
         this.disposables.delete(sender);
         this.active.decrementAndGet();
         this.drain();
      }

      @Override
      public void innerValue(boolean isLeft, Object o) {
         synchronized (this) {
            this.queue.offer(isLeft ? LEFT_VALUE : RIGHT_VALUE, o);
         }

         this.drain();
      }

      @Override
      public void innerClose(boolean isLeft, FlowableGroupJoin.LeftRightEndSubscriber index) {
         synchronized (this) {
            this.queue.offer(isLeft ? LEFT_CLOSE : RIGHT_CLOSE, index);
         }

         this.drain();
      }

      @Override
      public void innerCloseError(Throwable ex) {
         if (ExceptionHelper.addThrowable(this.error, ex)) {
            this.drain();
         } else {
            RxJavaPlugins.onError(ex);
         }
      }
   }

   interface JoinSupport {
      void innerError(Throwable ex);

      void innerComplete(FlowableGroupJoin.LeftRightSubscriber sender);

      void innerValue(boolean isLeft, Object o);

      void innerClose(boolean isLeft, FlowableGroupJoin.LeftRightEndSubscriber index);

      void innerCloseError(Throwable ex);
   }

   static final class LeftRightEndSubscriber extends AtomicReference<Subscription> implements FlowableSubscriber<Object>, Disposable {
      private static final long serialVersionUID = 1883890389173668373L;
      final FlowableGroupJoin.JoinSupport parent;
      final boolean isLeft;
      final int index;

      LeftRightEndSubscriber(FlowableGroupJoin.JoinSupport parent, boolean isLeft, int index) {
         this.parent = parent;
         this.isLeft = isLeft;
         this.index = index;
      }

      @Override
      public void dispose() {
         SubscriptionHelper.cancel(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == SubscriptionHelper.CANCELLED;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object t) {
         if (SubscriptionHelper.cancel(this)) {
            this.parent.innerClose(this.isLeft, this);
         }
      }

      public void onError(Throwable t) {
         this.parent.innerCloseError(t);
      }

      public void onComplete() {
         this.parent.innerClose(this.isLeft, this);
      }
   }

   static final class LeftRightSubscriber extends AtomicReference<Subscription> implements FlowableSubscriber<Object>, Disposable {
      private static final long serialVersionUID = 1883890389173668373L;
      final FlowableGroupJoin.JoinSupport parent;
      final boolean isLeft;

      LeftRightSubscriber(FlowableGroupJoin.JoinSupport parent, boolean isLeft) {
         this.parent = parent;
         this.isLeft = isLeft;
      }

      @Override
      public void dispose() {
         SubscriptionHelper.cancel(this);
      }

      @Override
      public boolean isDisposed() {
         return this.get() == SubscriptionHelper.CANCELLED;
      }

      @Override
      public void onSubscribe(Subscription s) {
         SubscriptionHelper.setOnce(this, s, Long.MAX_VALUE);
      }

      public void onNext(Object t) {
         this.parent.innerValue(this.isLeft, t);
      }

      public void onError(Throwable t) {
         this.parent.innerError(t);
      }

      public void onComplete() {
         this.parent.innerComplete(this);
      }
   }
}
