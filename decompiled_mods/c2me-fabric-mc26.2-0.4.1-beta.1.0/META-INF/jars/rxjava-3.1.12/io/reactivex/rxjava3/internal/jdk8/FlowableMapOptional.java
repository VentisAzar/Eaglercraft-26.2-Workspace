package io.reactivex.rxjava3.internal.jdk8;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableConditionalSubscriber;
import io.reactivex.rxjava3.internal.subscribers.BasicFuseableSubscriber;
import io.reactivex.rxjava3.operators.ConditionalSubscriber;
import java.util.Objects;
import java.util.Optional;
import org.reactivestreams.Subscriber;

public final class FlowableMapOptional<T, R> extends Flowable<R> {
   final Flowable<T> source;
   final Function<? super T, Optional<? extends R>> mapper;

   public FlowableMapOptional(Flowable<T> source, Function<? super T, Optional<? extends R>> mapper) {
      this.source = source;
      this.mapper = mapper;
   }

   @Override
   protected void subscribeActual(Subscriber<? super R> s) {
      if (s instanceof ConditionalSubscriber) {
         this.source.subscribe(new FlowableMapOptional.MapOptionalConditionalSubscriber<>((ConditionalSubscriber<? super R>)s, this.mapper));
      } else {
         this.source.subscribe(new FlowableMapOptional.MapOptionalSubscriber<>(s, this.mapper));
      }
   }

   static final class MapOptionalConditionalSubscriber<T, R> extends BasicFuseableConditionalSubscriber<T, R> {
      final Function<? super T, Optional<? extends R>> mapper;

      MapOptionalConditionalSubscriber(ConditionalSubscriber<? super R> downstream, Function<? super T, Optional<? extends R>> mapper) {
         super(downstream);
         this.mapper = mapper;
      }

      public void onNext(T t) {
         if (!this.tryOnNext(t)) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return true;
         }

         if (this.sourceMode != 0) {
            this.downstream.onNext(null);
            return true;
         }

         Optional<? extends R> result;
         try {
            result = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null Optional");
         } catch (Throwable ex) {
            this.fail(ex);
            return true;
         }

         return result.isPresent() ? this.downstream.tryOnNext((R)result.get()) : false;
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Override
      public R poll() throws Throwable {
         while (true) {
            T item = this.qs.poll();
            if (item == null) {
               return null;
            }

            Optional<? extends R> result = Objects.requireNonNull(this.mapper.apply(item), "The mapper returned a null Optional");
            if (result.isPresent()) {
               return (R)result.get();
            }

            if (this.sourceMode == 2) {
               this.qs.request(1L);
            }
         }
      }
   }

   static final class MapOptionalSubscriber<T, R> extends BasicFuseableSubscriber<T, R> implements ConditionalSubscriber<T> {
      final Function<? super T, Optional<? extends R>> mapper;

      MapOptionalSubscriber(Subscriber<? super R> downstream, Function<? super T, Optional<? extends R>> mapper) {
         super(downstream);
         this.mapper = mapper;
      }

      public void onNext(T t) {
         if (!this.tryOnNext(t)) {
            this.upstream.request(1L);
         }
      }

      @Override
      public boolean tryOnNext(T t) {
         if (this.done) {
            return true;
         }

         if (this.sourceMode != 0) {
            this.downstream.onNext(null);
            return true;
         }

         Optional<? extends R> result;
         try {
            result = Objects.requireNonNull(this.mapper.apply(t), "The mapper returned a null Optional");
         } catch (Throwable ex) {
            this.fail(ex);
            return true;
         }

         if (result.isPresent()) {
            this.downstream.onNext(result.get());
            return true;
         } else {
            return false;
         }
      }

      @Override
      public int requestFusion(int mode) {
         return this.transitiveBoundaryFusion(mode);
      }

      @Override
      public R poll() throws Throwable {
         while (true) {
            T item = this.qs.poll();
            if (item == null) {
               return null;
            }

            Optional<? extends R> result = Objects.requireNonNull(this.mapper.apply(item), "The mapper returned a null Optional");
            if (result.isPresent()) {
               return (R)result.get();
            }

            if (this.sourceMode == 2) {
               this.qs.request(1L);
            }
         }
      }
   }
}
