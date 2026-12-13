package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.functions.Consumer;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableConditionalSubscriber;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableSubscriber;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import org.reactivestreams.Subscriber;

public final class FlowableDoAfterNext<T> extends AbstractFlowableWithUpstream<T, T> {
   final Consumer<? super T> onAfterNext;

   public FlowableDoAfterNext(Flowable<T> source, Consumer<? super T> onAfterNext) {
      super(source);
      this.onAfterNext = onAfterNext;
   }

   @Override
   protected void subscribeActual(Subscriber<? super T> s) {
      if (s instanceof ConditionalSubscriber) {
         this.source.subscribe(new FlowableDoAfterNext.DoAfterConditionalSubscriber<>((ConditionalSubscriber<? super T>)s, this.onAfterNext));
      } else {
         this.source.subscribe(new FlowableDoAfterNext.DoAfterSubscriber<>(s, this.onAfterNext));
      }
   }

   static final class DoAfterConditionalSubscriber<T> extends BasicFuseableConditionalSubscriber<T, T> {
      final Consumer<? super T> onAfterNext;

      DoAfterConditionalSubscriber(ConditionalSubscriber<? super T> actual, Consumer<? super T> onAfterNext) {
         super(actual);
         this.onAfterNext = onAfterNext;
      }

      public void onNext(T t) {
         this.downstream.onNext(t);
         if (this.sourceMode == 0) {
            try {
               this.onAfterNext.accept(t);
            } catch (Throwable ex) {
               this.fail(ex);
            }
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         boolean b = this.downstream.tryOnNext(t);

         try {
            this.onAfterNext.accept(t);
         } catch (Throwable ex) {
            this.fail(ex);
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
         T v = this.qs.poll();
         if (v != null) {
            this.onAfterNext.accept(v);
         }

         return v;
      }
   }

   static final class DoAfterSubscriber<T> extends BasicFuseableSubscriber<T, T> {
      final Consumer<? super T> onAfterNext;

      DoAfterSubscriber(Subscriber<? super T> actual, Consumer<? super T> onAfterNext) {
         super(actual);
         this.onAfterNext = onAfterNext;
      }

      public void onNext(T t) {
         if (!this.done) {
            this.downstream.onNext(t);
            if (this.sourceMode == 0) {
               try {
                  this.onAfterNext.accept(t);
               } catch (Throwable ex) {
                  this.fail(ex);
               }
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public T poll() throws Throwable {
         T v = this.qs.poll();
         if (v != null) {
            this.onAfterNext.accept(v);
         }

         return v;
      }
   }
}
