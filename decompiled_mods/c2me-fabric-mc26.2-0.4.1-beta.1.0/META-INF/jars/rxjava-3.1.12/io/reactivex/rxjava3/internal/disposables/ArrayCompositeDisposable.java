package io.reactivex.rxjava3.internal.disposables;

import io.reactivex.rxjava3.disposables.Disposable;
import java.util.concurrent.atomic.AtomicReferenceArray;

public final class ArrayCompositeDisposable extends AtomicReferenceArray<Disposable> implements Disposable {
   private static final long serialVersionUID = 2746389416410565408L;

   public ArrayCompositeDisposable(int capacity) {
      super(capacity);
   }

   public boolean setResource(int index, Disposable resource) {
      Disposable o;
      do {
         o = this.get(index);
         if (o == DisposableHelper.DISPOSED) {
            resource.dispose();
            return false;
         }
      } while (!this.compareAndSet(index, o, resource));

      if (o != null) {
         o.dispose();
      }

      return true;
   }

   public Disposable replaceResource(int index, Disposable resource) {
      Disposable o;
      do {
         o = this.get(index);
         if (o == DisposableHelper.DISPOSED) {
            resource.dispose();
            return null;
         }
      } while (!this.compareAndSet(index, o, resource));

      return o;
   }

   @Override
   public void dispose() {
      if (this.get(0) != DisposableHelper.DISPOSED) {
         int s = this.length();

         for (int i = 0; i < s; i++) {
            Disposable o = this.get(i);
            if (o != DisposableHelper.DISPOSED) {
               o = this.getAndSet(i, DisposableHelper.DISPOSED);
               if (o != DisposableHelper.DISPOSED && o != null) {
                  o.dispose();
               }
            }
         }
      }
   }

   @Override
   public boolean isDisposed() {
      return this.get(0) == DisposableHelper.DISPOSED;
   }
}
