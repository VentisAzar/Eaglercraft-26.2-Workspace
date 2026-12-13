package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableConditionalSubscriber;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableSubscriber;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import java.util.Objects;
import org.reactivestreams.Subscriber;

public final class FlowableMap<T, U> extends AbstractFlowableWithUpstream<T, U> {
   final Function<? super T, ? extends U> mapper;

   public FlowableMap(Flowable<T> source, Function<? super T, ? extends U> mapper) {
      super(source);
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Subscriber<? super U> s) {
      if (s instanceof ConditionalSubscriber) {
         this.source.subscribe(new FlowableMap.MapConditionalSubscriber<>((ConditionalSubscriber<? super U>)s, this.mapper));
      } else {
         this.source.subscribe(new FlowableMap.MapSubscriber<>(s, this.mapper));
      }
   }

   static final class MapConditionalSubscriber<T, U> extends BasicFuseableConditionalSubscriber<T, U> {
      final Function<? super T, ? extends U> mapper;

      MapConditionalSubscriber(ConditionalSubscriber<? super U> actual, Function<? super T, ? extends U> function) {
         super(actual);
         this.mapper = function;
      }

      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(null);
            } else {
               U v;
               try {
                  v = Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.");
               } catch (Throwable ex) {
                  this.fail(ex);
                  return;
               }

               this.downstream.onNext(v);
            }
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return true;
         }

         if (this.sourceMode != 0) {
            this.downstream.tryOnNext(null);
            return true;
         }

         U v;
         try {
            v = Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.");
         } catch (Throwable ex) {
            this.fail(ex);
            return true;
         }

         return this.downstream.tryOnNext(v);
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public U poll() throws Throwable {
         T t = this.qs.poll();
         return t != null ? Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.") : null;
      }
   }

   static final class MapSubscriber<T, U> extends BasicFuseableSubscriber<T, U> {
      final Function<? super T, ? extends U> mapper;

      MapSubscriber(Subscriber<? super U> actual, Function<? super T, ? extends U> mapper) {
         super(actual);
         this.mapper = mapper;
      }

      public void onNext(T t) {
         if (!this.done) {
            if (this.sourceMode != 0) {
               this.downstream.onNext(null);
            } else {
               U v;
               try {
                  v = Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.");
               } catch (Throwable ex) {
                  this.fail(ex);
                  return;
               }

               this.downstream.onNext(v);
            }
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Nullable
      @Override
      public U poll() throws Throwable {
         T t = this.qs.poll();
         return t != null ? Objects.requireNonNull((U)this.mapper.apply(t), "The mapper function returned a null value.") : null;
      }
   }
}
