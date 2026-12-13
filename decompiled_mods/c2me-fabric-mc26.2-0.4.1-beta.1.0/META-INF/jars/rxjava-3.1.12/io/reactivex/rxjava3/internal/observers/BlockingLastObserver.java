package io.reactivex.rxjava3.internal.observers;

public final class BlockingLastObserver<T> extends BlockingBaseObserver<T> {
   @Override
   public void onNext(T t) {
      this.value = t;
   }

   @Override
   public void onError(Throwable t) {
      this.value = null;
      this.error = t;
      this.countDown();
   }
}
