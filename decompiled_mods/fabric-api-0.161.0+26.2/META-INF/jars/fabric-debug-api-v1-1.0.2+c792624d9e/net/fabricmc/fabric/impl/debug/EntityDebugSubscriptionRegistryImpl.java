package net.fabricmc.fabric.impl.debug;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.debug.v1.DebugValueFactory;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugValueSource.Registration;
import net.minecraft.world.entity.Entity;

public final class EntityDebugSubscriptionRegistryImpl {
   public static final Set<EntityDebugSubscriptionRegistryImpl.Entry> ENTITY_DEBUG_SUBSCRIPTIONS = new HashSet<>();

   public static <T, E extends Entity> void register(
      DebugSubscription<T> debugSubscription, Predicate<Entity> shouldSubscribe, DebugValueFactory<E, T> valueFactory
   ) {
      ENTITY_DEBUG_SUBSCRIPTIONS.add(new EntityDebugSubscriptionRegistryImpl.Entry(debugSubscription, shouldSubscribe, valueFactory));
   }

   public static void addDebugValues(Object entity, Registration registration) {
      for (EntityDebugSubscriptionRegistryImpl.Entry entry : ENTITY_DEBUG_SUBSCRIPTIONS) {
         if (entry.shouldSubscribe().test((Entity)entity)) {
            registration.register(entry.debugSubscription(), () -> entry.valueFactory().create((Entity)entity));
         }
      }
   }

   public record Entry(DebugSubscription<Object> debugSubscription, Predicate<Entity> shouldSubscribe, DebugValueFactory<Entity, ?> valueFactory) {
      @Override
      public boolean equals(Object o) {
         if (o != null && this.getClass() == o.getClass()) {
            EntityDebugSubscriptionRegistryImpl.Entry entry = (EntityDebugSubscriptionRegistryImpl.Entry)o;
            return Objects.equals(this.debugSubscription, entry.debugSubscription);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Objects.hash(this.debugSubscription);
      }
   }
}
