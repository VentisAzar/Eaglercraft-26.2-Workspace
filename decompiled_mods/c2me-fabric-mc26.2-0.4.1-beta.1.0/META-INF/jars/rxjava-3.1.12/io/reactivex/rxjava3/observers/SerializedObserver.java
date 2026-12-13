package io.reactivex.rxjava3.observers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.AppendOnlyLinkedArrayList;
import io.reactivex.rxjava3.internal.util.ExceptionHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

public final class SerializedObserver<T> implements Observer<T>, Disposable {
   final Observer<? super T> downstream;
   final boolean delayError;
   static final int QUEUE_LINK_SIZE = 4;
   Disposable upstream;
   boolean emitting;
   AppendOnlyLinkedArrayList<Object> queue;
   volatile boolean done;

   public SerializedObserver(@NonNull Observer<? super T> downstream) {
      this(downstream, false);
   }

   public SerializedObserver(@NonNull Observer<? super T> actual, boolean delayError) {
      this.downstream = actual;
      this.delayError = delayError;
   }

   @Override
   public void onSubscribe(@NonNull Disposable d) {
      if (DisposableHelper.validate(this.upstream, d)) {
         this.upstream = d;
         this.downstream.onSubscribe(this);
      }
   }

   @Override
   public void dispose() {
      this.done = true;
      this.upstream.dispose();
   }

   @Override
   public boolean isDisposed() {
      return this.upstream.isDisposed();
   }

   @Override
   public void onNext(@NonNull T t) {
      if (!this.done) {
         if (t == null) {
            this.upstream.dispose();
            this.onError(ExceptionHelper.createNullPointerException("onNext called with a null value."));
         } else {
            synchronized (this) {
               if (this.done) {
                  return;
               }

               if (this.emitting) {
                  AppendOnlyLinkedArrayList<Object> q = this.queue;
                  if (q == null) {
                     q = new AppendOnlyLinkedArrayList<>(4);
                     this.queue = q;
                  }

                  q.add(NotificationLite.next(t));
                  return;
               }

               this.emitting = true;
            }

            this.downstream.onNext(t);
            this.emitLoop();
         }
      }
   }

   @Override
   public void onError(@NonNull Throwable t) {
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         boolean reportError;
         synchronized (this) {
            if (this.done) {
               reportError = true;
            } else {
               if (this.emitting) {
                  this.done = true;
                  AppendOnlyLinkedArrayList<Object> q = this.queue;
                  if (q == null) {
                     q = new AppendOnlyLinkedArrayList<>(4);
                     this.queue = q;
                  }

                  Object err = NotificationLite.error(t);
                  if (this.delayError) {
                     q.add(err);
                  } else {
                     q.setFirst(err);
                  }

                  return;
               }

               this.done = true;
               this.emitting = true;
               reportError = false;
            }
         }

         if (reportError) {
            RxJavaPlugins.onError(t);
         } else {
            this.downstream.onError(t);
         }
      }
   }

   @Override
   public void onComplete() {
      if (!this.done) {
         synchronized (this) {
            if (this.done) {
               return;
            }

            if (this.emitting) {
               AppendOnlyLinkedArrayList<Object> q = this.queue;
               if (q == null) {
                  q = new AppendOnlyLinkedArrayList<>(4);
                  this.queue = q;
               }

               q.add(NotificationLite.complete());
               return;
            }

            this.done = true;
            this.emitting = true;
         }

         this.downstream.onComplete();
      }
   }

   void emitLoop() {
      AppendOnlyLinkedArrayList<Object> q;
      do {
         synchronized (this) {
            q = this.queue;
            if (q == null) {
               this.emitting = false;
               return;
            }

            this.queue = null;
         }
      } while (!q.accept(this.downstream));
   }
}
