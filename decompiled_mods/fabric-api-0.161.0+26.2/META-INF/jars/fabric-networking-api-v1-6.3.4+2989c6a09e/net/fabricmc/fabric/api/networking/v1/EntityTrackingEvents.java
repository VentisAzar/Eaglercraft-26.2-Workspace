package net.fabricmc.fabric.api.networking.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public final class EntityTrackingEvents {
   public static final Event<EntityTrackingEvents.StartTracking> START_TRACKING = EventFactory.createArrayBacked(
      EntityTrackingEvents.StartTracking.class, callbacks -> (trackedEntity, player) -> {
         for (EntityTrackingEvents.StartTracking callback : callbacks) {
            callback.onStartTracking(trackedEntity, player);
         }
      }
   );
   public static final Event<EntityTrackingEvents.StopTracking> STOP_TRACKING = EventFactory.createArrayBacked(
      EntityTrackingEvents.StopTracking.class, callbacks -> (trackedEntity, player) -> {
         for (EntityTrackingEvents.StopTracking callback : callbacks) {
            callback.onStopTracking(trackedEntity, player);
         }
      }
   );

   private EntityTrackingEvents() {
   }

   @FunctionalInterface
   public interface StartTracking {
      void onStartTracking(Entity var1, ServerPlayer var2);
   }

   @FunctionalInterface
   public interface StopTracking {
      void onStopTracking(Entity var1, ServerPlayer var2);
   }
}
