package io.reactivex.rxjava3.internal.disposables;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.core.MaybeObserver;
import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.operators.QueueDisposable;

public enum EmptyDisposable implements QueueDisposable<Object> {
   INSTANCE,
   NEVER;

   @Override
   public void dispose() {
   }

   @Override
   public boolean isDisposed() {
      return this == INSTANCE;
   }

   public static void complete(Observer<?> observer) {
      observer.onSubscribe(INSTANCE);
      observer.onComplete();
   }

   public static void complete(MaybeObserver<?> observer) {
      observer.onSubscribe(INSTANCE);
      observer.onComplete();
   }

   public static void error(Throwable e, Observer<?> observer) {
      observer.onSubscribe(INSTANCE);
      observer.onError(e);
   }

   public static void complete(CompletableObserver observer) {
      observer.onSubscribe(INSTANCE);
      observer.onComplete();
   }

   public static void error(Throwable e, CompletableObserver observer) {
      observer.onSubscribe(INSTANCE);
      observer.onError(e);
   }

   public static void error(Throwable e, SingleObserver<?> observer) {
      observer.onSubscribe(INSTANCE);
      observer.onError(e);
   }

   public static void error(Throwable e, MaybeObserver<?> observer) {
      observer.onSubscribe(INSTANCE);
      observer.onError(e);
   }

   @Override
   public boolean offer(Object value) {
      throw new UnsupportedOperationException("Should not be called!");
   }

   @Override
   public boolean offer(Object v1, Object v2) {
      throw new UnsupportedOperationException("Should not be called!");
   }

   @Nullable
   @Override
   public Object poll() {
      return null;
   }

   @Override
   public boolean isEmpty() {
      return true;
   }

   @Override
   public void clear() {
   }

   @Override
   public int requestFusion(int mode) {
      return mode & 2;
   }
}
