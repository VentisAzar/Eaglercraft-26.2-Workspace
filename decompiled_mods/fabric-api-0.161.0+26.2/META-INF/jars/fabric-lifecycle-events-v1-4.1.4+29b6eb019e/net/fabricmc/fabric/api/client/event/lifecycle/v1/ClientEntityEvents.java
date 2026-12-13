package net.fabricmc.fabric.api.client.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

public final class ClientEntityEvents {
   public static final Event<ClientEntityEvents.Load> ENTITY_LOAD = EventFactory.createArrayBacked(
      ClientEntityEvents.Load.class, callbacks -> (entity, level) -> {
         for (ClientEntityEvents.Load callback : callbacks) {
            callback.onLoad(entity, level);
         }
      }
   );
   public static final Event<ClientEntityEvents.Unload> ENTITY_UNLOAD = EventFactory.createArrayBacked(
      ClientEntityEvents.Unload.class, callbacks -> (entity, level) -> {
         for (ClientEntityEvents.Unload callback : callbacks) {
            callback.onUnload(entity, level);
         }
      }
   );

   private ClientEntityEvents() {
   }

   @FunctionalInterface
   public interface Load {
      void onLoad(Entity var1, ClientLevel var2);
   }

   @FunctionalInterface
   public interface Unload {
      void onUnload(Entity var1, ClientLevel var2);
   }
}
