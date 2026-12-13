package dev.architectury.event;

public interface Event<T> {
   T invoker();

   void register(T var1);

   default void register(EventPriority priority, T listener) {
      this.register(listener);
   }

   void unregister(T var1);

   boolean isRegistered(T var1);

   void clearListeners();
}
