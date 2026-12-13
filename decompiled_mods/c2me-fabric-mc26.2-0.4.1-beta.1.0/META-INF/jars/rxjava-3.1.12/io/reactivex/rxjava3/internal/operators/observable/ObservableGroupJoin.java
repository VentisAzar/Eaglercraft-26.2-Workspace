package io.reactivex.rxjava3.internal.operators.observable;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.core.ObservableSource;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.BiFunction;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.SpscLinkedArrayQueue;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.subjects.UnicastSubject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class ObservableGroupJoin<TLeft, TRight, TLeftEnd, TRightEnd, R> extends AbstractObservableWithUpstream<TLeft, R> {
   final ObservableSource<? extends TRight> other;
   final Function<? super TLeft, ? extends ObservableSource<TLeftEnd>> leftEnd;
   final Function<? super TRight, ? extends ObservableSource<TRightEnd>> rightEnd;
   final BiFunction<? super TLeft, ? super Observable<TRight>, ? extends R> resultSelector;

   public ObservableGroupJoin(
      ObservableSource<TLeft> source,
      ObservableSource<? extends TRight> other,
      Function<? super TLeft, ? extends ObservableSource<TLeftEnd>> leftEnd,
      Function<? super TRight, ? extends ObservableSource<TRightEnd>> rightEnd,
      BiFunction<? super TLeft, ? super Observable<TRight>, ? extends R> resultSelector
   ) {
      super(source);
      this.other = other;
      this.leftEnd = leftEnd;
      this.rightEnd = rightEnd;
      this.resultSelector = resultSelector;
   }

   @Override
   protected void subscribeActual(Observer<? super R> observer) {
      ObservableGroupJoin.GroupJoinDisposable<TLeft, TRight, TLeftEnd, TRightEnd, R> parent = new ObservableGroupJoin.GroupJoinDisposable<>(
         observer, this.leftEnd, this.rightEnd, this.resultSelector
      );
      observer.onSubscribe(parent);
      ObservableGroupJoin.LeftRightObserver left = new ObservableGroupJoin.LeftRightObserver(parent, true);
      parent.disposables.add(left);
      ObservableGroupJoin.LeftRightObserver right = new ObservableGroupJoin.LeftRightObserver(parent, false);
      parent.disposables.add(right);
      this.source.subscribe(left);
      this.other.subscribe(right);
   }

   static final class GroupJoinDisposable<TLeft, TRight, TLeftEnd, TRightEnd, R> extends AtomicInteger implements Disposable, ObservableGroupJoin.JoinSupport {
      private static final long serialVersionUID = -6071216598687999801L;
      final Observer<? super R> downstream;
      final SpscLinkedArrayQueue<Object> queue;
      final CompositeDisposable disposables;
      final Map<Integer, UnicastSubject<TRight>> lefts;
      final Map<Integer, TRight> rights;
      final AtomicReference<Throwable> error;
      final Function<? super TLeft, ? extends ObservableSource<TLeftEnd>> leftEnd;
      final Function<? super TRight, ? extends ObservableSource<TRightEnd>> rightEnd;
      final BiFunction<? super TLeft, ? super Observable<TRight>, ? extends R> resultSelector;
      final AtomicInteger active;
      int leftIndex;
      int rightIndex;
      volatile boolean cancelled;
      static final Integer LEFT_VALUE = 1;
      static final Integer RIGHT_VALUE = 2;
      static final Integer LEFT_CLOSE = 3;
      static final Integer RIGHT_CLOSE = 4;

      GroupJoinDisposable(
         Observer<? super R> actual,
         Function<? super TLeft, ? extends ObservableSource<TLeftEnd>> leftEnd,
         Function<? super TRight, ? extends ObservableSource<TRightEnd>> rightEnd,
         BiFunction<? super TLeft, ? super Observable<TRight>, ? extends R> resultSelector
      ) {
         this.downstream = actual;
         this.disposables = new CompositeDisposable();
         this.queue = new SpscLinkedArrayQueue<>(Observable.bufferSize());
         this.lefts = new LinkedHashMap<>();
         this.rights = new LinkedHashMap<>();
         this.error = new AtomicReference<>();
         this.leftEnd = leftEnd;
         this.rightEnd = rightEnd;
         this.resultSelector = resultSelector;
         this.active = new AtomicInteger(2);
      }

      @Override
      public void dispose() {
         if (!this.cancelled) {
            this.cancelled = true;
            this.cancelAll();
            if (this.getAndIncrement() == 0) {
               this.queue.clear();
            }
         }
      }

      @Override
      public boolean isDisposed() {
         return this.cancelled;
      }

      void cancelAll() {
         this.disposables.dispose();
      }

      void errorAll(Observer<?> a) {
         Throwable ex = ExceptionHelper.terminate(this.error);

         for (UnicastSubject<TRight> up : this.lefts.values()) {
            up.onError(ex);
         }

         this.lefts.clear();
         this.rights.clear();
         a.onError(ex);
      }

      void fail(Throwable exc, Observer<?> a, SpscLinkedArrayQueue<?> q) {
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
            Observer<? super R> a = this.downstream;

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
                  for (UnicastSubject<?> up : this.lefts.values()) {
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
                     UnicastSubject<TRight> up = UnicastSubject.create();
                     int idx = this.leftIndex++;
                     this.lefts.put(idx, up);

                     ObservableSource<TLeftEnd> p;
                     try {
                        p = Objects.requireNonNull((ObservableSource<TLeftEnd>)this.leftEnd.apply(left), "The leftEnd returned a null ObservableSource");
                     } catch (Throwable exc) {
                        this.fail(exc, a, q);
                        return;
                     }

                     ObservableGroupJoin.LeftRightEndObserver end = new ObservableGroupJoin.LeftRightEndObserver(this, true, idx);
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

                     a.onNext(w);

                     for (TRight right : this.rights.values()) {
                        up.onNext(right);
                     }
                  } else if (mode == RIGHT_VALUE) {
                     TRight right = (TRight)val;
                     int idx = this.rightIndex++;
                     this.rights.put(idx, right);

                     ObservableSource<TRightEnd> p;
                     try {
                        p = Objects.requireNonNull((ObservableSource<TRightEnd>)this.rightEnd.apply(right), "The rightEnd returned a null ObservableSource");
                     } catch (Throwable exc) {
                        this.fail(exc, a, q);
                        return;
                     }

                     ObservableGroupJoin.LeftRightEndObserver end = new ObservableGroupJoin.LeftRightEndObserver(this, false, idx);
                     this.disposables.add(end);
                     p.subscribe(end);
                     ex = this.error.get();
                     if (ex != null) {
                        q.clear();
                        this.cancelAll();
                        this.errorAll(a);
                        return;
                     }

                     for (UnicastSubject<TRight> up : this.lefts.values()) {
                        up.onNext(right);
                     }
                  } else if (mode == LEFT_CLOSE) {
                     ObservableGroupJoin.LeftRightEndObserver end = (ObservableGroupJoin.LeftRightEndObserver)val;
                     UnicastSubject<TRight> up = this.lefts.remove(end.index);
                     this.disposables.remove(end);
                     if (up != null) {
                        up.onComplete();
                     }
                  } else {
                     ObservableGroupJoin.LeftRightEndObserver end = (ObservableGroupJoin.LeftRightEndObserver)val;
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
      public void innerComplete(ObservableGroupJoin.LeftRightObserver sender) {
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
      public void innerClose(boolean isLeft, ObservableGroupJoin.LeftRightEndObserver index) {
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

      void innerComplete(ObservableGroupJoin.LeftRightObserver sender);

      void innerValue(boolean isLeft, Object o);

      void innerClose(boolean isLeft, ObservableGroupJoin.LeftRightEndObserver index);

      void innerCloseError(Throwable ex);
   }

   static final class LeftRightEndObserver extends AtomicReference<Disposable> implements Observer<Object>, Disposable {
      private static final long serialVersionUID = 1883890389173668373L;
      final ObservableGroupJoin.JoinSupport parent;
      final boolean isLeft;
      final int index;

      LeftRightEndObserver(ObservableGroupJoin.JoinSupport parent, boolean isLeft, int index) {
         this.parent = parent;
         this.isLeft = isLeft;
         this.index = index;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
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
      public void onNext(Object t) {
         if (DisposableHelper.dispose(this)) {
            this.parent.innerClose(this.isLeft, this);
         }
      }

      @Override
      public void onError(Throwable t) {
         this.parent.innerCloseError(t);
      }

      @Override
      public void onComplete() {
         this.parent.innerClose(this.isLeft, this);
      }
   }

   static final class LeftRightObserver extends AtomicReference<Disposable> implements Observer<Object>, Disposable {
      private static final long serialVersionUID = 1883890389173668373L;
      final ObservableGroupJoin.JoinSupport parent;
      final boolean isLeft;

      LeftRightObserver(ObservableGroupJoin.JoinSupport parent, boolean isLeft) {
         this.parent = parent;
         this.isLeft = isLeft;
      }

      @Override
      public void dispose() {
         DisposableHelper.dispose(this);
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
      public void onNext(Object t) {
         this.parent.innerValue(this.isLeft, t);
      }

      @Override
      public void onError(Throwable t) {
         this.parent.innerError(t);
      }

      @Override
      public void onComplete() {
         this.parent.innerComplete(this);
      }
   }
}
