package net.fabricmc.fabric.api.event.client.player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.player.Inventory;

public final class ClientHotbarScrollEvents {
   public static final Event<ClientHotbarScrollEvents.Allow> ALLOW = EventFactory.createArrayBacked(
      ClientHotbarScrollEvents.Allow.class, listeners -> (inventory, currentSlot, newSlot, xOffset, yOffset) -> {
         for (ClientHotbarScrollEvents.Allow listener : listeners) {
            boolean allow = listener.allowScroll(inventory, currentSlot, newSlot, xOffset, yOffset);
            if (!allow) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ClientHotbarScrollEvents.Before> BEFORE = EventFactory.createArrayBacked(
      ClientHotbarScrollEvents.Before.class, listeners -> (inventory, currentSlot, newSlot, xOffset, yOffset) -> {
         for (ClientHotbarScrollEvents.Before listener : listeners) {
            listener.beforeScroll(inventory, currentSlot, newSlot, xOffset, yOffset);
         }
      }
   );
   public static final Event<ClientHotbarScrollEvents.After> AFTER = EventFactory.createArrayBacked(
      ClientHotbarScrollEvents.After.class, listeners -> (inventory, currentSlot, newSlot, xOffset, yOffset) -> {
         for (ClientHotbarScrollEvents.After listener : listeners) {
            listener.afterScroll(inventory, currentSlot, newSlot, xOffset, yOffset);
         }
      }
   );

   private ClientHotbarScrollEvents() {
   }

   @FunctionalInterface
   public interface After {
      void afterScroll(Inventory var1, int var2, int var3, double var4, double var6);
   }

   @FunctionalInterface
   public interface Allow {
      boolean allowScroll(Inventory var1, int var2, int var3, double var4, double var6);
   }

   @FunctionalInterface
   public interface Before {
      void beforeScroll(Inventory var1, int var2, int var3, double var4, double var6);
   }
}
