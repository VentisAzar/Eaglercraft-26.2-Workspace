package io.reactivex.rxjava3.subscribers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.FlowableSubscriber;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.SubscriptionHelper;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public final class SafeSubscriber<T> implements FlowableSubscriber<T>, Subscription {
   final Subscriber<? super T> downstream;
   Subscription upstream;
   boolean done;

   public SafeSubscriber(@NonNull Subscriber<? super T> downstream) {
      this.downstream = downstream;
   }

   @Override
   public void onSubscribe(@NonNull Subscription s) {
      if (SubscriptionHelper.validate(this.upstream, s)) {
         this.upstream = s;

         try {
            this.downstream.onSubscribe(this);
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            this.done = true;

            try {
               s.cancel();
            } catch (Throwable e1) {
               Exceptions.throwIfFatal(e1);
               RxJavaPlugins.onError(new CompositeException(e, e1));
               return;
            }

            RxJavaPlugins.onError(e);
         }
      }
   }

   public void onNext(@NonNull T t) {
      if (!this.done) {
         if (this.upstream == null) {
            this.onNextNoSubscription();
         } else if (t == null) {
            Throwable ex = ExceptionHelper.createNullPointerException("onNext called with a null Throwable.");

            try {
               this.upstream.cancel();
            } catch (Throwable e1) {
               Exceptions.throwIfFatal(e1);
               this.onError(new CompositeException(ex, e1));
               return;
            }

            this.onError(ex);
         } else {
            try {
               this.downstream.onNext(t);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);

               try {
                  this.upstream.cancel();
               } catch (Throwable e1) {
                  Exceptions.throwIfFatal(e1);
                  this.onError(new CompositeException(e, e1));
                  return;
               }

               this.onError(e);
            }
         }
      }
   }

   void onNextNoSubscription() {
      this.done = true;
      Throwable ex = new NullPointerException("Subscription not set!");

      try {
         this.downstream.onSubscribe(EmptySubscription.INSTANCE);
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         RxJavaPlugins.onError(new CompositeException(ex, e));
         return;
      }

      try {
         this.downstream.onError(ex);
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         RxJavaPlugins.onError(new CompositeException(ex, e));
      }
   }

   public void onError(@NonNull Throwable t) {
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         this.done = true;
         if (this.upstream == null) {
            Throwable npe = new NullPointerException("Subscription not set!");

            try {
               this.downstream.onSubscribe(EmptySubscription.INSTANCE);
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(new CompositeException(t, npe, e));
               return;
            }

            try {
               this.downstream.onError(new CompositeException(t, npe));
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(new CompositeException(t, npe, e));
            }
         } else {
            if (t == null) {
               t = ExceptionHelper.createNullPointerException("onError called with a null Throwable.");
            }

            try {
               this.downstream.onError(t);
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               RxJavaPlugins.onError(new CompositeException(t, ex));
            }
         }
      }
   }

   public void onComplete() {
      if (!this.done) {
         this.done = true;
         if (this.upstream == null) {
            this.onCompleteNoSubscription();
         } else {
            try {
               this.downstream.onComplete();
            } catch (Throwable e) {
               Exceptions.throwIfFatal(e);
               RxJavaPlugins.onError(e);
            }
         }
      }
   }

   void onCompleteNoSubscription() {
      Throwable ex = new NullPointerException("Subscription not set!");

      try {
         this.downstream.onSubscribe(EmptySubscription.INSTANCE);
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         RxJavaPlugins.onError(new CompositeException(ex, e));
         return;
      }

      try {
         this.downstream.onError(ex);
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);
         RxJavaPlugins.onError(new CompositeException(ex, e));
      }
   }

   public void request(long n) {
      try {
         this.upstream.request(n);
      } catch (Throwable e) {
         Exceptions.throwIfFatal(e);

         try {
            this.upstream.cancel();
         } catch (Throwable e1) {
            Exceptions.throwIfFatal(e1);
            RxJavaPlugins.onError(new CompositeException(e, e1));
            return;
         }

         RxJavaPlugins.onError(e);
      }
   }

   public void cancel() {
      try {
         this.upstream.cancel();
      } catch (Throwable e1) {
         Exceptions.throwIfFatal(e1);
         RxJavaPlugins.onError(e1);
      }
   }
}
