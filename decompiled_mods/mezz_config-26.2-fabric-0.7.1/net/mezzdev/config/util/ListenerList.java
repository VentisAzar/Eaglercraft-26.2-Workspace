package net.mezzdev.config.util;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public final class ListenerList<T> {
   private final List<ListenerList.Registration<T>> registrations = new CopyOnWriteArrayList<>();

   public Runnable add(T listener) {
      Objects.requireNonNull(listener, "listener");
      ListenerList.Registration<T> registration = new ListenerList.Registration<>(this, listener);
      this.registrations.add(registration);
      return registration::remove;
   }

   public List<T> snapshot() {
      return this.registrations.stream().map(ListenerList.Registration::listener).toList();
   }

   private void remove(ListenerList.Registration<T> registration) {
      this.registrations.remove(registration);
   }

   private static final class Registration<T> {
      private final ListenerList<T> owner;
      private final T listener;
      private final AtomicBoolean removed = new AtomicBoolean();

      private Registration(ListenerList<T> owner, T listener) {
         this.owner = owner;
         this.listener = listener;
      }

      private T listener() {
         return this.listener;
      }

      private void remove() {
         if (this.removed.compareAndSet(false, true)) {
            this.owner.remove(this);
         }
      }
   }
}
