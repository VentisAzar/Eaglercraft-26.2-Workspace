package io.reactivex.rxjava3.internal.operators.single;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.SingleSource;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.reactivestreams.Publisher;

public final class SingleInternalHelper {
   private SingleInternalHelper() {
      throw new IllegalStateException("No instances!");
   }

   public static Supplier<NoSuchElementException> emptyThrower() {
      return SingleInternalHelper.NoSuchElementSupplier.INSTANCE;
   }

   public static <T> Function<SingleSource<? extends T>, Publisher<? extends T>> toFlowable() {
      return SingleInternalHelper.ToFlowable.INSTANCE;
   }

   public static <T> Iterable<? extends Flowable<T>> iterableToFlowable(final Iterable<? extends SingleSource<? extends T>> sources) {
      return new SingleInternalHelper.ToFlowableIterable<>(sources);
   }

   enum NoSuchElementSupplier implements Supplier<NoSuchElementException> {
      INSTANCE;

      public NoSuchElementException get() {
         return new NoSuchElementException();
      }
   }

   enum ToFlowable implements Function<SingleSource, Publisher> {
      INSTANCE;

      public Publisher apply(SingleSource v) {
         return new SingleToFlowable(v);
      }
   }

   static final class ToFlowableIterable<T> implements Iterable<Flowable<T>> {
      private final Iterable<? extends SingleSource<? extends T>> sources;

      ToFlowableIterable(Iterable<? extends SingleSource<? extends T>> sources) {
         this.sources = sources;
      }

      @Override
      public Iterator<Flowable<T>> iterator() {
         return new SingleInternalHelper.ToFlowableIterator<>(this.sources.iterator());
      }
   }

   static final class ToFlowableIterator<T> implements Iterator<Flowable<T>> {
      private final Iterator<? extends SingleSource<? extends T>> sit;

      ToFlowableIterator(Iterator<? extends SingleSource<? extends T>> sit) {
         this.sit = sit;
      }

      @Override
      public boolean hasNext() {
         return this.sit.hasNext();
      }

      public Flowable<T> next() {
         return new SingleToFlowable<>((SingleSource<? extends T>)this.sit.next());
      }

      @Override
      public void remove() {
         throw new UnsupportedOperationException();
      }
   }
}
