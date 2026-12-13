package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableConditionalSubscriber;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableSubscriber;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;

public final class FlowableDoOnEach<T> extends AbstractFlowableWithUpstream<T, T> {
   final Consumer<? super T> onNext;
   final Consumer<? super Throwable> onError;
   final Action onComplete;
   final Action onAfterTerminate;

   public FlowableDoOnEach(Flowable<T> source, Consumer<? super T> onNext, Consumer<? super Throwable> onError, Action onComplete, Action onAfterTerminate) {
      super(source);
      this.onNext = onNext;
      this.onError = onError;
      this.onComplete = onComplete;
      this.onAfterTerminate = onAfterTerminate;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      if (s instanceof ConditionalSubscriber) {
         this.source
            .subscribe(
               new FlowableDoOnEach.DoOnEachConditionalSubscriber<>(
                  (ConditionalSubscriber<? super T>)s, this.onNext, this.onError, this.onComplete, this.onAfterTerminate
               )
            );
      } else {
         this.source.subscribe(new FlowableDoOnEach.DoOnEachSubscriber<>(s, this.onNext, this.onError, this.onComplete, this.onAfterTerminate));
      }
   }

   static final class DoOnEachConditionalSubscriber<T> extends BasicFuseableConditionalSubscriber<T, T> {
      final Consumer<? super T> onNext;
      final Consumer<? super Throwable> onError;
      final Action onComplete;
      final Action onAfterTerminate;

      DoOnEachConditionalSubscriber(
         ConditionalSubscriber<? super T> actual, Consumer<? super T> onNext, Consumer<? super Throwable> onError, Action onComplete, Action onAfterTerminate
      ) {
         super(actual);
         this.onNext = onNext;
         this.onError = onError;
         this.onComplete = onComplete;
         this.onAfterTerminate = onAfterTerminate;
      }

      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(null);
            } else {
               try {
                  this.onNext.accept(t);
               } catch (Throwable e) {
                  this.fail(e);
                  return;
               }

               this.downstream.onNext(t);
            }
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         try {
            this.onNext.accept(t);
         } catch (Throwable e) {
            this.fail(e);
            return false;
         }

         return this.downstream.tryOnNext(t);
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            boolean relay = true;

            try {
               this.onError.accept(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(new CompositeException(t, e));
               relay = false;
            }

            if (relay) {
               this.downstream.onError(t);
            }

            try {
               this.onAfterTerminate.run();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            try {
               this.onComplete.run();
            } catch (Throwable e) {
               this.fail(e);
               return;
            }

            this.done = true;
            this.downstream.onComplete();

            try {
               this.onAfterTerminate.run();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v;
         try {
            v = this.qs.poll();
         } catch (Throwable var14) {
            Throwable ex = var14;
            Exceptions.throwIfFatal(var14);

            try {
               this.onError.accept(ex);
            } catch (Throwable exc) {
               Exceptions.throwIfFatal(exc);
               throw new CompositeException(var14, exc);
            }

            throw ExceptionHelper.throwIfThrowable(var14);
         }

         if (v != null) {
            try {
               this.onNext.accept(v);
            } catch (Throwable var12) {
               Throwable ex = var12;
               Exceptions.throwIfFatal(var12);

               try {
                  this.onError.accept(ex);
               } catch (Throwable exc) {
                  Exceptions.throwIfFatal(exc);
                  throw new CompositeException(var12, exc);
               }

               throw ExceptionHelper.throwIfThrowable(var12);
            } finally {
               this.onAfterTerminate.run();
            }
         } else if (this.sourceMode == 1) {
            this.onComplete.run();
            this.onAfterTerminate.run();
         }

         return v;
      }
   }

   static final class DoOnEachSubscriber<T> extends BasicFuseableSubscriber<T, T> {
      final Consumer<? super T> onNext;
      final Consumer<? super Throwable> onError;
      final Action onComplete;
      final Action onAfterTerminate;

      DoOnEachSubscriber(
         Subscriber<? super T> actual, Consumer<? super T> onNext, Consumer<? super Throwable> onError, Action onComplete, Action onAfterTerminate
      ) {
         super(actual);
         this.onNext = onNext;
         this.onError = onError;
         this.onComplete = onComplete;
         this.onAfterTerminate = onAfterTerminate;
      }

      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(null);
            } else {
               try {
                  this.onNext.accept(t);
               } catch (Throwable e) {
                  this.fail(e);
                  return;
               }

               this.downstream.onNext(t);
            }
         }
      }

      @Override
      public void onError(Throwable t) {
         if (this.done) {
            RxJavaPlugins.onError(t);
         } else {
            this.done = true;
            boolean relay = true;

            try {
               this.onError.accept(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               this.downstream.onError(new CompositeException(t, e));
               relay = false;
            }

            if (relay) {
               this.downstream.onError(t);
            }

            try {
               this.onAfterTerminate.run();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }

      @Override
      public void onComplete() {
         if (!this.done) {
            try {
               this.onComplete.run();
            } catch (Throwable e) {
               this.fail(e);
               return;
            }

            this.done = true;
            this.downstream.onComplete();

            try {
               this.onAfterTerminate.run();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v;
         try {
            v = this.qs.poll();
         } catch (Throwable var14) {
            Throwable ex = var14;
            Exceptions.throwIfFatal(var14);

            try {
               this.onError.accept(ex);
            } catch (Throwable exc) {
               Exceptions.throwIfFatal(exc);
               throw new CompositeException(var14, exc);
            }

            throw ExceptionHelper.throwIfThrowable(var14);
         }

         if (v != null) {
            try {
               this.onNext.accept(v);
            } catch (Throwable var12) {
               Throwable ex = var12;
               Exceptions.throwIfFatal(var12);

               try {
                  this.onError.accept(ex);
               } catch (Throwable exc) {
                  Exceptions.throwIfFatal(exc);
                  throw new CompositeException(var12, exc);
               }

               throw ExceptionHelper.throwIfThrowable(var12);
            } finally {
               this.onAfterTerminate.run();
            }
         } else if (this.sourceMode == 1) {
            this.onComplete.run();
            this.onAfterTerminate.run();
         }

         return v;
      }
   }
}
