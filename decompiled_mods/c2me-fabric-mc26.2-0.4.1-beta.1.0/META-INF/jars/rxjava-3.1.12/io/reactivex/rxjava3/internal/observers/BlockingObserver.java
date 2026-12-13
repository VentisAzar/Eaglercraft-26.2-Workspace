package io.reactivex.rxjava3.internal.observers;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReference;

public final class BlockingObserver<T> extends AtomicReference<Disposable> implements Observer<T>, Disposable {
   private static final long serialVersionUID = -4875965440900746268L;
   public static final Object TERMINATED = new Object();
   final Queue<Object> queue;

   public BlockingObserver(Queue<Object> queue) {
      this.queue = queue;
   }

   @Override
   public void onSubscribe(Disposable d) {
      DisposableHelper.setOnce(this, d);
   }

   @Override
   public void onNext(T t) {
      this.queue.offer(NotificationLite.next(t));
   }

   @Override
   public void onError(Throwable t) {
      this.queue.offer(NotificationLite.error(t));
   }

   @Override
   public void onComplete() {
      this.queue.offer(NotificationLite.complete());
   }

   @Override
   public void dispose() {
      if (DisposableHelper.dispose(this)) {
         this.queue.offer(TERMINATED);
      }
   }

   @Override
   public boolean isDisposed() {
      return this.get() == DisposableHelper.DISPOSED;
   }
}
