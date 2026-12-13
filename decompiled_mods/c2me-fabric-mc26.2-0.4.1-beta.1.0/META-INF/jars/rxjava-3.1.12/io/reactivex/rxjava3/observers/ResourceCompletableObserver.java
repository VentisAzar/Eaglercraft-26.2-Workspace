package io.reactivex.rxjava3.observers;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.core.CompletableObserver;
import io.reactivex.rxjava3.disposables.Disposable;
import io.reactivex.rxjava3.internal.disposables.DisposableHelper;
import io.reactivex.rxjava3.internal.disposables.ListCompositeDisposable;
import io.reactivex.rxjava3.internal.util.EndConsumerHelper;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public abstract class ResourceCompletableObserver implements CompletableObserver, Disposable {
   private final AtomicReference<Disposable> upstream = new AtomicReference<>();
   private final ListCompositeDisposable resources = new ListCompositeDisposable();

   public final void add(@NonNull Disposable resource) {
      Objects.requireNonNull(resource, "resource is null");
      this.resources.add(resource);
   }

   @Override
   public final void onSubscribe(@NonNull Disposable d) {
      if (EndConsumerHelper.setOnce(this.upstream, d, this.getClass())) {
         this.onStart();
      }
   }

   protected void onStart() {
   }

   @Override
   public final void dispose() {
      if (DisposableHelper.dispose(this.upstream)) {
         this.resources.dispose();
      }
   }

   @Override
   public final boolean isDisposed() {
      return DisposableHelper.isDisposed(this.upstream.get());
   }
}
