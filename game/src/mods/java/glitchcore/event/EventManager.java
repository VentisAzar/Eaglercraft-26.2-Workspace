package glitchcore.event;

import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.jodah.typetools.TypeResolver;
import net.jodah.typetools.TypeResolver.Unknown;

public class EventManager {
   private static Map<Class<? extends Event>, Consumer<? extends Event>[]> listeners = new HashMap<>();
   private static final Object lock = new Object();

   public static <T extends Event> void addListener(Consumer<T> listener) {
      Class<T> eventClass = getEventClass(listener);
      synchronized (lock) {
         if (listeners.containsKey(eventClass)) {
            Consumer<? extends Event>[] arr = listeners.get(eventClass);
            int len = arr.length;
            arr = Arrays.copyOf(arr, len + 1);
            arr[len] = listener;
            listeners.replace(eventClass, arr);
         } else {
            listeners.computeIfAbsent(eventClass, key -> new Consumer[]{listener});
         }
      }
   }

   public static <T extends Event> void fire(T event) {
      Class<? extends Event> eventClass = (Class<? extends Event>)event.getClass();
      Consumer<? extends Event>[] currentListeners = listeners.get(eventClass);
      if (currentListeners != null) {
         for (Consumer<? extends Event> listener : currentListeners) {
            listener.accept(event);
            if (event.isCancellable() && event.isCancelled()) {
               break;
            }
         }
      }
   }

   public static ImmutableSet<Class<? extends Event>> getRequiredEvents() {
      return ImmutableSet.copyOf(listeners.keySet());
   }

   private static <T extends Event> Class<T> getEventClass(Consumer<T> consumer) {
      Class<T> eventClass = TypeResolver.resolveRawArgument(Consumer.class, consumer.getClass());
      if (eventClass == Unknown.class) {
         throw new IllegalStateException("Failed to resolve consumer event type: " + consumer.toString());
      } else {
         return eventClass;
      }
   }
}
