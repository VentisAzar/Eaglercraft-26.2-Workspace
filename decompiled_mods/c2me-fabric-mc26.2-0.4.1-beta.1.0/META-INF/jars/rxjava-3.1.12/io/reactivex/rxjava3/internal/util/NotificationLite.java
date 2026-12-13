package io.reactivex.rxjava3.internal.util;

import io.reactivex.rxjava3.core.Observer;
import io.reactivex.rxjava3.disposables.Disposable;
import java.io.Serializable;
import java.util.Objects;
import org.reactivestreams.Subscriber;
import org.reactivestreams.Subscription;

public enum NotificationLite {
   COMPLETE;

   public static <T> Object next(T value) {
      return value;
   }

   public static Object complete() {
      return COMPLETE;
   }

   public static Object error(Throwable e) {
      return new NotificationLite.ErrorNotification(e);
   }

   public static Object subscription(Subscription s) {
      return new NotificationLite.SubscriptionNotification(s);
   }

   public static Object disposable(Disposable d) {
      return new NotificationLite.DisposableNotification(d);
   }

   public static boolean isComplete(Object o) {
      return o == COMPLETE;
   }

   public static boolean isError(Object o) {
      return o instanceof NotificationLite.ErrorNotification;
   }

   public static boolean isSubscription(Object o) {
      return o instanceof NotificationLite.SubscriptionNotification;
   }

   public static boolean isDisposable(Object o) {
      return o instanceof NotificationLite.DisposableNotification;
   }

   public static <T> T getValue(Object o) {
      return (T)o;
   }

   public static Throwable getError(Object o) {
      return ((NotificationLite.ErrorNotification)o).e;
   }

   public static Subscription getSubscription(Object o) {
      return ((NotificationLite.SubscriptionNotification)o).upstream;
   }

   public static Disposable getDisposable(Object o) {
      return ((NotificationLite.DisposableNotification)o).upstream;
   }

   public static <T> boolean accept(Object o, Subscriber<? super T> s) {
      if (o == COMPLETE) {
         s.onComplete();
         return true;
      } else if (o instanceof NotificationLite.ErrorNotification) {
         s.onError(((NotificationLite.ErrorNotification)o).e);
         return true;
      } else {
         s.onNext(o);
         return false;
      }
   }

   public static <T> boolean accept(Object o, Observer<? super T> observer) {
      if (o == COMPLETE) {
         observer.onComplete();
         return true;
      } else if (o instanceof NotificationLite.ErrorNotification) {
         observer.onError(((NotificationLite.ErrorNotification)o).e);
         return true;
      } else {
         observer.onNext((T)o);
         return false;
      }
   }

   public static <T> boolean acceptFull(Object o, Subscriber<? super T> s) {
      if (o == COMPLETE) {
         s.onComplete();
         return true;
      } else if (o instanceof NotificationLite.ErrorNotification) {
         s.onError(((NotificationLite.ErrorNotification)o).e);
         return true;
      } else if (o instanceof NotificationLite.SubscriptionNotification) {
         s.onSubscribe(((NotificationLite.SubscriptionNotification)o).upstream);
         return false;
      } else {
         s.onNext(o);
         return false;
      }
   }

   public static <T> boolean acceptFull(Object o, Observer<? super T> observer) {
      if (o == COMPLETE) {
         observer.onComplete();
         return true;
      } else if (o instanceof NotificationLite.ErrorNotification) {
         observer.onError(((NotificationLite.ErrorNotification)o).e);
         return true;
      } else if (o instanceof NotificationLite.DisposableNotification) {
         observer.onSubscribe(((NotificationLite.DisposableNotification)o).upstream);
         return false;
      } else {
         observer.onNext((T)o);
         return false;
      }
   }

   @Override
   public String toString() {
      return "NotificationLite.Complete";
   }

   static final class DisposableNotification implements Serializable {
      private static final long serialVersionUID = -7482590109178395495L;
      final Disposable upstream;

      DisposableNotification(Disposable d) {
         this.upstream = d;
      }

      @Override
      public String toString() {
         return "NotificationLite.Disposable[" + this.upstream + "]";
      }
   }

   static final class ErrorNotification implements Serializable {
      private static final long serialVersionUID = -8759979445933046293L;
      final Throwable e;

      ErrorNotification(Throwable e) {
         this.e = e;
      }

      @Override
      public String toString() {
         return "NotificationLite.Error[" + this.e + "]";
      }

      @Override
      public int hashCode() {
         return this.e.hashCode();
      }

      @Override
      public boolean equals(Object obj) {
         if (obj instanceof NotificationLite.ErrorNotification) {
            NotificationLite.ErrorNotification n = (NotificationLite.ErrorNotification)obj;
            return Objects.equals(this.e, n.e);
         } else {
            return false;
         }
      }
   }

   static final class SubscriptionNotification implements Serializable {
      private static final long serialVersionUID = -1322257508628817540L;
      final Subscription upstream;

      SubscriptionNotification(Subscription s) {
         this.upstream = s;
      }

      @Override
      public String toString() {
         return "NotificationLite.Subscription[" + this.upstream + "]";
      }
   }
}
