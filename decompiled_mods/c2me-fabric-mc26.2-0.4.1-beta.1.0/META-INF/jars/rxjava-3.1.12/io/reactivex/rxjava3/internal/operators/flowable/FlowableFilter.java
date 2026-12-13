package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.functions.Predicate;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableConditionalSubscriber;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableSubscriber;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import io.reactivex.rxjava3.operators.QueueSubscription;
import org.reactivestreams.Subscriber;

public final class FlowableFilter<T> extends AbstractFlowableWithUpstream<T, T> {
   final Predicate<? super T> predicate;

   public FlowableFilter(Flowable<T> source, Predicate<? super T> predicate) {
      super(source);
      this.predicate = predicate;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      if (s instanceof ConditionalSubscriber) {
         this.source.subscribe(new FlowableFilter.FilterConditionalSubscriber<>((ConditionalSubscriber<? super T>)s, this.predicate));
      } else {
         this.source.subscribe(new FlowableFilter.FilterSubscriber<>(s, this.predicate));
      }
   }

   static final class FilterConditionalSubscriber<T> extends BasicFuseableConditionalSubscriber<T, T> {
      final Predicate<? super T> filter;

      FilterConditionalSubscriber(ConditionalSubscriber<? super T> actual, Predicate<? super T> filter) {
         super(actual);
         this.filter = filter;
      }

      public void onNext(T t) {
         if (!this.tryOnNext(t)) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         if (this.sourceMode != 0) {
            return this.downstream.tryOnNext(null);
         }

         boolean b;
         try {
            b = this.filter.test(t);
         } catch (Throwable e) {
            this.fail(e);
            return true;
         }

         return b && this.downstream.tryOnNext(t);
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         QueueSubscription<T> qs = this.qs;
         Predicate<? super T> f = this.filter;

         while (true) {
            T t = qs.poll();
            if (t == null) {
               return null;
            }

            if (f.test(t)) {
               return t;
            }

            if (this.sourceMode == 2) {
               qs.request(1L);
            }
         }
      }
   }

   static final class FilterSubscriber<T> extends BasicFuseableSubscriber<T, T> implements ConditionalSubscriber<T> {
      final Predicate<? super T> filter;

      FilterSubscriber(Subscriber<? super T> actual, Predicate<? super T> filter) {
         super(actual);
         this.filter = filter;
      }

      public void onNext(T t) {
         if (!this.tryOnNext(t)) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return false;
         }

         if (this.sourceMode != 0) {
            this.downstream.onNext(null);
            return true;
         }

         boolean b;
         try {
            b = this.filter.test(t);
         } catch (Throwable e) {
            this.fail(e);
            return true;
         }

         if (b) {
            this.downstream.onNext(t);
         }

         return b;
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         QueueSubscription<T> qs = this.qs;
         Predicate<? super T> f = this.filter;

         while (true) {
            T t = qs.poll();
            if (t == null) {
               return null;
            }

            if (f.test(t)) {
               return t;
            }

            if (this.sourceMode == 2) {
               qs.request(1L);
            }
         }
      }
   }
}
