package net.fabricmc.fabric.api.event.lifecycle.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ServerEntityEvents {
   public static final Event<ServerEntityEvents.Load> ENTITY_LOAD = EventFactory.createArrayBacked(
      ServerEntityEvents.Load.class, callbacks -> (entity, level) -> {
         for (ServerEntityEvents.Load callback : callbacks) {
            callback.onLoad(entity, level);
         }
      }
   );
   public static final Event<ServerEntityEvents.AllowLoad> ALLOW_LOAD = EventFactory.createArrayBacked(
      ServerEntityEvents.AllowLoad.class, callbacks -> (entity, level, spawnReason, isLoadedFromDisk) -> {
         for (ServerEntityEvents.AllowLoad callback : callbacks) {
            if (!callback.onAllowLoad(entity, level, spawnReason, isLoadedFromDisk)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<ServerEntityEvents.Unload> ENTITY_UNLOAD = EventFactory.createArrayBacked(
      ServerEntityEvents.Unload.class, callbacks -> (entity, level) -> {
         for (ServerEntityEvents.Unload callback : callbacks) {
            callback.onUnload(entity, level);
         }
      }
   );
   public static final Event<ServerEntityEvents.EquipmentChange> EQUIPMENT_CHANGE = EventFactory.createArrayBacked(
      ServerEntityEvents.EquipmentChange.class, callbacks -> (livingEntity, equipmentSlot, previous, next) -> {
         for (ServerEntityEvents.EquipmentChange callback : callbacks) {
            callback.onChange(livingEntity, equipmentSlot, previous, next);
         }
      }
   );

   private ServerEntityEvents() {
   }

   @FunctionalInterface
   public interface AllowLoad {
      boolean onAllowLoad(Entity var1, ServerLevel var2, @Nullable EntitySpawnReason var3, boolean var4);
   }

   @FunctionalInterface
   public interface EquipmentChange {
      void onChange(LivingEntity var1, EquipmentSlot var2, ItemStack var3, ItemStack var4);
   }

   @FunctionalInterface
   public interface Load {
      void onLoad(Entity var1, ServerLevel var2);
   }

   @FunctionalInterface
   public interface Unload {
      void onUnload(Entity var1, ServerLevel var2);
   }
}
