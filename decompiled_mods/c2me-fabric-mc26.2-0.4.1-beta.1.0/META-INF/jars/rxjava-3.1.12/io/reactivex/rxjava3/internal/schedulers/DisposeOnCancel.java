package io.reactivex.rxjava3.internal.schedulers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

final class DisposeOnCancel implements Future<Object> {
   final Disposable upstream;

   DisposeOnCancel(Disposable d) {
      this.upstream = d;
   }

   @Override
   public boolean cancel(boolean mayInterruptIfRunning) {
      this.upstream.dispose();
      return false;
   }

   @Override
   public boolean isCancelled() {
      return false;
   }

   @Override
   public boolean isDone() {
      return false;
   }

   @Override
   public Object get() {
      return null;
   }

   @Override
   public Object get(long timeout, @NonNull TimeUnit unit) {
      return null;
   }
}
