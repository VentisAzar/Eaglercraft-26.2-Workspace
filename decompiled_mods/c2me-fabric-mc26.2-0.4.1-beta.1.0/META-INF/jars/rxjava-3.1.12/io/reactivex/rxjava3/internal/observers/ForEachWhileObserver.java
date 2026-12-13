package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.exceptions.CompositeException;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.concurrent.atomic.AtomicReference;

public final class ForEachWhileObserver<T> extends AtomicReference<Disposable> implements Observer<T>, Disposable {
   private static final long serialVersionUID = -4403180040475402120L;
   final Predicate<? super T> onNext;
   final Consumer<? super Throwable> onError;
   final Action onComplete;
   boolean done;

   public ForEachWhileObserver(Predicate<? super T> onNext, Consumer<? super Throwable> onError, Action onComplete) {
      this.onNext = onNext;
      this.onError = onError;
      this.onComplete = onComplete;
   }

   @Override
   public void onSubscribe(Disposable d) {
      DisposableHelper.setOnce(this, d);
   }

   @Override
   public void onNext(T t) {
      if (!this.done) {
         boolean b;
         try {
            b = this.onNext.test(t);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            this.dispose();
            this.onError(ex);
            return;
         }

         if (!b) {
            this.dispose();
            this.onComplete();
         }
      }
   }

   @Override
   public void onError(Throwable t) {
      if (this.done) {
         RxJavaPlugins.onError(t);
      } else {
         this.done = true;

         try {
            this.onError.accept(t);
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(new CompositeException(t, ex));
         }
      }
   }

   @Override
   public void onComplete() {
      if (!this.done) {
         this.done = true;

         try {
            this.onComplete.run();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            RxJavaPlugins.onError(ex);
         }
      }
   }

   @Override
   public void dispose() {
      DisposableHelper.dispose(this);
   }

   @Override
   public boolean isDisposed() {
      return DisposableHelper.isDisposed(this.get());
   }
}
