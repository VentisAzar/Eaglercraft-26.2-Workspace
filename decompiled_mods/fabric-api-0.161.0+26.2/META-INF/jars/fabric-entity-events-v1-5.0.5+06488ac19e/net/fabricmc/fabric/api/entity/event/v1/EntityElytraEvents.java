package net.fabricmc.fabric.api.entity.event.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;

public final class EntityElytraEvents {
   public static final Event<EntityElytraEvents.Allow> ALLOW = EventFactory.createArrayBacked(EntityElytraEvents.Allow.class, listeners -> entity -> {
      for (EntityElytraEvents.Allow listener : listeners) {
         if (!listener.allowElytraFlight(entity)) {
            return false;
         }
      }

      return true;
   });
   public static final Event<EntityElytraEvents.Custom> CUSTOM = EventFactory.createArrayBacked(
      EntityElytraEvents.Custom.class, listeners -> (entity, tickElytra) -> {
         for (EntityElytraEvents.Custom listener : listeners) {
            if (listener.useCustomElytra(entity, tickElytra)) {
               return true;
            }
         }

         return false;
      }
   );

   private EntityElytraEvents() {
   }

   @FunctionalInterface
   public interface Allow {
      boolean allowElytraFlight(LivingEntity var1);
   }

   @FunctionalInterface
   public interface Custom {
      boolean useCustomElytra(LivingEntity var1, boolean var2);
   }
}
