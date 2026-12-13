package io.reactivex.rxjava3.internal.operators.flowable;

import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.exceptions.Exceptions;
import io.reactivex.rxjava3.functions.Function;
import io.reactivex.rxjava3.functions.Supplier;
import io.reactivex.rxjava3.internal.subscriptions.EmptySubscription;
import io.reactivex.rxjava3.internal.subscriptions.ScalarSubscription;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import java.util.Objects;
import org.reactivestreams.Publisher;
import org.reactivestreams.Subscriber;

public final class FlowableScalarXMap {
   private FlowableScalarXMap() {
      throw new IllegalStateException("No instances!");
   }

   public static <T, R> boolean tryScalarXMapSubscribe(
      Publisher<T> source, Subscriber<? super R> subscriber, Function<? super T, ? extends Publisher<? extends R>> mapper
   ) {
      if (source instanceof Supplier) {
         T t;
         try {
            t = (T)((Supplier)source).get();
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(ex, subscriber);
            return true;
         }

         if (t == null) {
            EmptySubscription.complete(subscriber);
            return true;
         }

         Publisher<? extends R> r;
         try {
            r = Objects.requireNonNull((Publisher<? extends R>)mapper.apply(t), "The mapper returned a null Publisher");
         } catch (Throwable ex) {
            Exceptions.throwIfFatal(ex);
            EmptySubscription.error(ex, subscriber);
            return true;
         }

         if (r instanceof Supplier) {
            R u;
            try {
               u = (R)((Supplier)r).get();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               EmptySubscription.error(ex, subscriber);
               return true;
            }

            if (u == null) {
               EmptySubscription.complete(subscriber);
               return true;
            }

            subscriber.onSubscribe(new ScalarSubscription<>(subscriber, u));
         } else {
            r.subscribe(subscriber);
         }

         return true;
      } else {
         return false;
      }
   }

   public static <T, U> Flowable<U> scalarXMap(final T value, final Function<? super T, ? extends Publisher<? extends U>> mapper) {
      return RxJavaPlugins.onAssembly(new FlowableScalarXMap.ScalarXMapFlowable<>(value, mapper));
   }

   static final class ScalarXMapFlowable<T, R> extends Flowable<R> {
      final T value;
      final Function<? super T, ? extends Publisher<? extends R>> mapper;

      ScalarXMapFlowable(T value, Function<? super T, ? extends Publisher<? extends R>> mapper) {
         this.value = value;
         this.mapper = mapper;
      }

      @Override
      public void subscribeActual(Subscriber<? super R> s) {
         Publisher<? extends R> other;
         try {
            other = Objects.requireNonNull((Publisher<? extends R>)this.mapper.apply(this.value), "The mapper returned a null Publisher");
         } catch (Throwable e) {
            Exceptions.throwIfFatal(e);
            EmptySubscription.error(e, s);
            return;
         }

         if (other instanceof Supplier) {
            R u;
            try {
               u = (R)((Supplier)other).get();
            } catch (Throwable ex) {
               Exceptions.throwIfFatal(ex);
               EmptySubscription.error(ex, s);
               return;
            }

            if (u == null) {
               EmptySubscription.complete(s);
               return;
            }

            s.onSubscribe(new ScalarSubscription<>(s, u));
         } else {
            other.subscribe(s);
         }
      }
   }
}
