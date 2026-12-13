package io.reactivex.rxjava3.core;

import io.reactivex.rxjava3.annotations.NonNull;
import io.reactivex.rxjava3.annotations.Nullable;
import io.reactivex.rxjava3.internal.util.NotificationLite;
import java.util.Objects;

public final class Notification<T> {
   final Object value;
   static final Notification<Object> COMPLETE = new Notification<>(null);

   private Notification(@Nullable Object value) {
      this.value = value;
   }

   public boolean isOnComplete() {
      return this.value == null;
   }

   public boolean isOnError() {
      return NotificationLite.isError(this.value);
   }

   public boolean isOnNext() {
      Object o = this.value;
      return o != null && !NotificationLite.isError(o);
   }

   @Nullable
   public T getValue() {
      Object o = this.value;
      return (T)(o != null && !NotificationLite.isError(o) ? this.value : null);
   }

   @Nullable
   public Throwable getError() {
      Object o = this.value;
      return NotificationLite.isError(o) ? NotificationLite.getError(o) : null;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof Notification) {
         Notification<?> n = (Notification<?>)obj;
         return Objects.equals(this.value, n.value);
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      Object o = this.value;
      return o != null ? o.hashCode() : 0;
   }

   @Override
   public String toString() {
      Object o = this.value;
      if (o == null) {
         return "OnCompleteNotification";
      } else {
         return NotificationLite.isError(o) ? "OnErrorNotification[" + NotificationLite.getError(o) + "]" : "OnNextNotification[" + this.value + "]";
      }
   }

   @NonNull
   public static <T> Notification<T> createOnNext(T value) {
      Objects.requireNonNull(value, "value is null");
      return new Notification<>(value);
   }

   @NonNull
   public static <T> Notification<T> createOnError(@NonNull Throwable error) {
      Objects.requireNonNull(error, "error is null");
      return new Notification<>(NotificationLite.error(error));
   }

   @NonNull
   public static <T> Notification<T> createOnComplete() {
      return (Notification<T>)COMPLETE;
   }
}
