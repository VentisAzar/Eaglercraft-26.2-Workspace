package io.reactivex.rxjava3.subjects;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.util.AppendOnlyLinkedArrayList;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;

final class SerializedSubject<T> extends Subject<T> implements AppendOnlyLinkedArrayList.NonThrowingPredicate<Object> {
   final Subject<T> actual;
   boolean emitting;
   AppendOnlyLinkedArrayList<Object> queue;
   volatile boolean done;

   SerializedSubject(final Subject<T> actual) {
      this.actual = actual;
   }

   @Override
   protected void subscribeActual(Observer<? super T> observer) {
      this.actual.subscribe(observer);
   }

   @Override
   public void onSubscribe(Disposable d) {
      boolean cancel;
      if (!this.done) {
         synchronized (this) {
            if (this.done) {
               cancel = true;
            } else {
               if (this.emitting) {
                  AppendOnlyLinkedArrayList<Object> q = this.queue;
                  if (q == null) {
                     q = new AppendOnlyLinkedArrayList<>(4);
                     this.queue = q;
                  }

                  q.add(NotificationLite.disposable(d));
                  return;
               }

               this.emitting = true;
               cancel = false;
            }
         }
      } else {
         cancel = true;
      }

      if (cancel) {
         d.dispose();
      } else {
         this.actual.onSubscribe(d);
         this.emitLoop();
      }
   }

   @Override
   public void onNext(T t) {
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

               q.add(NotificationLite.next(t));
               return;
            }

            this.emitting = true;
         }

         this.actual.onNext(t);
         this.emitLoop();
      }
   }

   @Override
   public void onError(Throwable t) {
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         boolean reportError;
         synchronized (this) {
            if (this.done) {
               reportError = true;
            } else {
               this.done = true;
               if (this.emitting) {
                  AppendOnlyLinkedArrayList<Object> q = this.queue;
                  if (q == null) {
                     q = new AppendOnlyLinkedArrayList<>(4);
                     this.queue = q;
                  }

                  q.setFirst(NotificationLite.error(t));
                  return;
               }

               reportError = false;
               this.emitting = true;
            }
         }

         if (reportError) {
            RxJavaPlugins.onError(t);
         } else {
            this.actual.onError(t);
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

            this.done = true;
            if (this.emitting) {
               AppendOnlyLinkedArrayList<Object> q = this.queue;
               if (q == null) {
                  q = new AppendOnlyLinkedArrayList<>(4);
                  this.queue = q;
               }

               q.add(NotificationLite.complete());
               return;
            }

            this.emitting = true;
         }

         this.actual.onComplete();
      }
   }

   void emitLoop() {
      while (true) {
         AppendOnlyLinkedArrayList<Object> q;
         synchronized (this) {
            q = this.queue;
            if (q == null) {
               this.emitting = false;
               return;
            }

            this.queue = null;
         }

         q.forEachWhile(this);
      }
   }

   @Override
   public boolean test(Object o) {
      return NotificationLite.acceptFull(o, this.actual);
   }

   @Override
   public boolean hasObservers() {
      return this.actual.hasObservers();
   }

   @Override
   public boolean hasThrowable() {
      return this.actual.hasThrowable();
   }

   @Nullable
   @Override
   public Throwable getThrowable() {
      return this.actual.getThrowable();
   }

   @Override
   public boolean hasComplete() {
      return this.actual.hasComplete();
   }
}
