package io.reactivex.rxjava3.internal.util;

import io.reactivex.rxjava3.functions.Action;
import io.reactivex.rxjava3.functions.Consumer;
import java.util.concurrent.CountDownLatch;

public final class BlockingIgnoringReceiver extends CountDownLatch implements Consumer<Throwable>, Action {
   public Throwable error;

   public BlockingIgnoringReceiver() {
      super(1);
   }

   public void accept(Throwable e) {
      this.error = e;
      this.countDown();
   }

   @Override
   public void run() {
      this.countDown();
   }
}
