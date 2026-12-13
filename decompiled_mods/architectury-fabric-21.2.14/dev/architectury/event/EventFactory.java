package dev.architectury.event;

import com.google.common.reflect.AbstractInvocationHandler;
import dev.architectury.annotations.ForgeEvent;
import dev.architectury.annotations.ForgeEventCancellable;
import dev.architectury.event.fabric.EventFactoryImpl;
import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class EventFactory {
   private EventFactory() {
   }

   public static <T> Event<T> of(Function<List<T>, T> function) {
      return new EventFactory.EventImpl<>(function);
   }

   @SafeVarargs
   public static <T> Event<T> createLoop(T... typeGetter) {
      if (typeGetter.length != 0) {
         throw new IllegalStateException("array must be empty!");
      } else {
         return createLoop((Class<T>)typeGetter.getClass().getComponentType());
      }
   }

   private static <T, R> R invokeMethod(T listener, Method method, Object[] args) throws Throwable {
      return (R)MethodHandles.lookup().unreflect(method).bindTo(listener).invokeWithArguments(args);
   }

   public static <T> Event<T> createLoop(Class<T> clazz) {
      return of(listeners -> (T)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, new AbstractInvocationHandler() {
         protected Object handleInvocation(Object proxy, Method method, Object[] args) throws Throwable {
            for (T listener : listeners) {
               EventFactory.invokeMethod(listener, method, args);
            }

            return null;
         }
      }));
   }

   @SafeVarargs
   public static <T> Event<T> createEventResult(T... typeGetter) {
      if (typeGetter.length != 0) {
         throw new IllegalStateException("array must be empty!");
      } else {
         return createEventResult((Class<T>)typeGetter.getClass().getComponentType());
      }
   }

   public static <T> Event<T> createEventResult(Class<T> clazz) {
      return of(listeners -> (T)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, new AbstractInvocationHandler() {
         protected Object handleInvocation(Object proxy, Method method, Object[] args) throws Throwable {
            for (T listener : listeners) {
               EventResult result = Objects.requireNonNull(EventFactory.invokeMethod(listener, method, args));
               if (result.interruptsFurtherEvaluation()) {
                  return result;
               }
            }

            return EventResult.pass();
         }
      }));
   }

   @SafeVarargs
   public static <T> Event<T> createCompoundEventResult(T... typeGetter) {
      if (typeGetter.length != 0) {
         throw new IllegalStateException("array must be empty!");
      } else {
         return createCompoundEventResult((Class<T>)typeGetter.getClass().getComponentType());
      }
   }

   public static <T> Event<T> createCompoundEventResult(Class<T> clazz) {
      return of(listeners -> (T)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, new AbstractInvocationHandler() {
         protected Object handleInvocation(Object proxy, Method method, Object[] args) throws Throwable {
            for (T listener : listeners) {
               CompoundEventResult result = Objects.requireNonNull(EventFactory.invokeMethod(listener, method, args));
               if (result.interruptsFurtherEvaluation()) {
                  return result;
               }
            }

            return CompoundEventResult.pass();
         }
      }));
   }

   @Deprecated(forRemoval = true)
   @SafeVarargs
   public static <T> Event<T> createInteractionResult(T... typeGetter) {
      if (typeGetter.length != 0) {
         throw new IllegalStateException("array must be empty!");
      } else {
         return createInteractionResult((Class<T>)typeGetter.getClass().getComponentType());
      }
   }

   @Deprecated(forRemoval = true)
   public static <T> Event<T> createInteractionResult(Class<T> clazz) {
      return of(listeners -> (T)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, new AbstractInvocationHandler() {
         protected Object handleInvocation(Object proxy, Method method, Object[] args) throws Throwable {
            for (T listener : listeners) {
               InteractionResult result = Objects.requireNonNull(EventFactory.invokeMethod(listener, method, args));
               if (result != InteractionResult.PASS) {
                  return result;
               }
            }

            return InteractionResult.PASS;
         }
      }));
   }

   @SafeVarargs
   public static <T> Event<Consumer<T>> createConsumerLoop(T... typeGetter) {
      if (typeGetter.length != 0) {
         throw new IllegalStateException("array must be empty!");
      } else {
         return createConsumerLoop((Class<T>)typeGetter.getClass().getComponentType());
      }
   }

   public static <T> Event<Consumer<T>> createConsumerLoop(Class<T> clazz) {
      Event<Consumer<T>> event = of(
         listeners -> (Consumer<T>)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{Consumer.class}, new AbstractInvocationHandler() {
            protected Object handleInvocation(Object proxy, Method method, Object[] args) throws Throwable {
               for (Consumer<T> listener : listeners) {
                  EventFactory.invokeMethod(listener, method, args);
               }

               return null;
            }
         })
      );
      Class<?> superClass = clazz;

      while (!superClass.isAnnotationPresent(ForgeEvent.class)) {
         superClass = superClass.getSuperclass();
         if (superClass == null) {
            return event;
         }
      }

      return attachToForge(event);
   }

   @SafeVarargs
   public static <T> Event<EventActor<T>> createEventActorLoop(T... typeGetter) {
      if (typeGetter.length != 0) {
         throw new IllegalStateException("array must be empty!");
      } else {
         return createEventActorLoop((Class<T>)typeGetter.getClass().getComponentType());
      }
   }

   public static <T> Event<EventActor<T>> createEventActorLoop(Class<T> clazz) {
      Event<EventActor<T>> event = of(
         listeners -> (EventActor<T>)Proxy.newProxyInstance(
            EventFactory.class.getClassLoader(), new Class[]{EventActor.class}, new AbstractInvocationHandler() {
               protected Object handleInvocation(Object proxy, Method method, Object[] args) throws Throwable {
                  for (EventActor<T> listener : listeners) {
                     EventResult result = EventFactory.invokeMethod(listener, method, args);
                     if (result.interruptsFurtherEvaluation()) {
                        return result;
                     }
                  }

                  return EventResult.pass();
               }
            }
         )
      );
      Class<?> superClass = clazz;

      while (!superClass.isAnnotationPresent(ForgeEventCancellable.class)) {
         superClass = superClass.getSuperclass();
         if (superClass == null) {
            superClass = clazz;

            while (!superClass.isAnnotationPresent(ForgeEvent.class)) {
               superClass = superClass.getSuperclass();
               if (superClass == null) {
                  return event;
               }
            }

            return attachToForgeEventActor(event);
         }
      }

      return attachToForgeEventActorCancellable(event);
   }

   @ExpectPlatform
   @Internal
   @Transformed
   public static <T> Event<Consumer<T>> attachToForge(Event<Consumer<T>> event) {
      return EventFactoryImpl.attachToForge(event);
   }

   @ExpectPlatform
   @Internal
   @Transformed
   public static <T> Event<EventActor<T>> attachToForgeEventActor(Event<EventActor<T>> event) {
      return EventFactoryImpl.attachToForgeEventActor(event);
   }

   @ExpectPlatform
   @Internal
   @Transformed
   public static <T> Event<EventActor<T>> attachToForgeEventActorCancellable(Event<EventActor<T>> event) {
      return EventFactoryImpl.attachToForgeEventActorCancellable(event);
   }

   private static class EventImpl<T> implements Event<T> {
      private static final Comparator<EventFactory.EventImpl.Listener<?>> BY_PRIORITY = Comparator.comparingInt(it -> it.priority().ordinal());
      private final Function<List<T>, T> function;
      private T invoker = (T)null;
      private final ArrayList<EventFactory.EventImpl.Listener<T>> listeners;

      public EventImpl(Function<List<T>, T> function) {
         this.function = function;
         this.listeners = new ArrayList<>();
      }

      @Override
      public T invoker() {
         if (this.invoker == null) {
            this.update();
         }

         return this.invoker;
      }

      @Override
      public void register(T listener) {
         this.register(EventPriority.NORMAL, listener);
      }

      @Override
      public void register(EventPriority priority, T listener) {
         this.listeners.add(new EventFactory.EventImpl.Listener<>(priority, listener));
         this.invoker = null;
      }

      @Override
      public void unregister(T listener) {
         for (int i = 0; i < this.listeners.size(); i++) {
            if (Objects.equals(this.listeners.get(i).listener(), listener)) {
               this.listeners.remove(i);
               this.listeners.trimToSize();
               this.invoker = null;
               return;
            }
         }
      }

      @Override
      public boolean isRegistered(T listener) {
         for (EventFactory.EventImpl.Listener<T> entry : this.listeners) {
            if (Objects.equals(entry.listener(), listener)) {
               return true;
            }
         }

         return false;
      }

      @Override
      public void clearListeners() {
         this.listeners.clear();
         this.listeners.trimToSize();
         this.invoker = null;
      }

      public void update() {
         if (this.listeners.size() == 1) {
            this.invoker = this.listeners.getFirst().listener();
         } else {
            this.invoker = this.function.apply(this.sortedListeners());
         }
      }

      private List<T> sortedListeners() {
         ArrayList<EventFactory.EventImpl.Listener<T>> sorted = new ArrayList<>(this.listeners);
         sorted.sort(BY_PRIORITY);
         List<T> result = new ArrayList<>(sorted.size());

         for (EventFactory.EventImpl.Listener<T> entry : sorted) {
            result.add(entry.listener());
         }

         return result;
      }

      private record Listener<T>(EventPriority priority, T listener) {
      }
   }
}
