package io.reactivex.rxjava3.internal.observers;

public final class BlockingFirstObserver<T> extends BlockingBaseObserver<T> {
   @Override
   public void onNext(T t) {
      if (this.value == null) {
         this.value = t;
         this.upstream.dispose();
         this.countDown();
      }
   }

   @Override
   public void onError(Throwable t) {
      if (this.value == null) {
         this.error = t;
      }

      this.countDown();
   }
}
