package net.fabricmc.fabric.api.entity.event.v1;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public final class EntitySleepEvents {
   public static final Event<EntitySleepEvents.AllowSleeping> ALLOW_SLEEPING = EventFactory.createArrayBacked(
      EntitySleepEvents.AllowSleeping.class, callbacks -> (player, sleepingPos) -> {
         for (EntitySleepEvents.AllowSleeping callback : callbacks) {
            BedSleepingProblem reason = callback.allowSleep(player, sleepingPos);
            if (reason != null) {
               return reason;
            }
         }

         return null;
      }
   );
   public static final Event<EntitySleepEvents.StartSleeping> START_SLEEPING = EventFactory.createArrayBacked(
      EntitySleepEvents.StartSleeping.class, callbacks -> (entity, sleepingPos) -> {
         for (EntitySleepEvents.StartSleeping callback : callbacks) {
            callback.onStartSleeping(entity, sleepingPos);
         }
      }
   );
   public static final Event<EntitySleepEvents.StopSleeping> STOP_SLEEPING = EventFactory.createArrayBacked(
      EntitySleepEvents.StopSleeping.class, callbacks -> (entity, sleepingPos) -> {
         for (EntitySleepEvents.StopSleeping callback : callbacks) {
            callback.onStopSleeping(entity, sleepingPos);
         }
      }
   );
   public static final Event<EntitySleepEvents.AllowBed> ALLOW_BED = EventFactory.createArrayBacked(
      EntitySleepEvents.AllowBed.class, callbacks -> (entity, sleepingPos, state, vanillaResult) -> {
         for (EntitySleepEvents.AllowBed callback : callbacks) {
            EventResult result = callback.allowBed(entity, sleepingPos, state, vanillaResult);
            if (result != EventResult.PASS) {
               return result;
            }
         }

         return EventResult.PASS;
      }
   );
   public static final Event<EntitySleepEvents.AllowNearbyMonsters> ALLOW_NEARBY_MONSTERS = EventFactory.createArrayBacked(
      EntitySleepEvents.AllowNearbyMonsters.class, callbacks -> (player, sleepingPos, vanillaResult) -> {
         for (EntitySleepEvents.AllowNearbyMonsters callback : callbacks) {
            EventResult result = callback.allowNearbyMonsters(player, sleepingPos, vanillaResult);
            if (result != EventResult.PASS) {
               return result;
            }
         }

         return EventResult.PASS;
      }
   );
   public static final Event<EntitySleepEvents.AllowResettingTime> ALLOW_RESETTING_TIME = EventFactory.createArrayBacked(
      EntitySleepEvents.AllowResettingTime.class, callbacks -> player -> {
         for (EntitySleepEvents.AllowResettingTime callback : callbacks) {
            if (!callback.allowResettingTime(player)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<EntitySleepEvents.ModifySleepingDirection> MODIFY_SLEEPING_DIRECTION = EventFactory.createArrayBacked(
      EntitySleepEvents.ModifySleepingDirection.class, callbacks -> (entity, sleepingPos, sleepingDirection) -> {
         for (EntitySleepEvents.ModifySleepingDirection callback : callbacks) {
            sleepingDirection = callback.modifySleepDirection(entity, sleepingPos, sleepingDirection);
         }

         return sleepingDirection;
      }
   );
   public static final Event<EntitySleepEvents.AllowSettingSpawn> ALLOW_SETTING_SPAWN = EventFactory.createArrayBacked(
      EntitySleepEvents.AllowSettingSpawn.class, callbacks -> (player, sleepingPos) -> {
         for (EntitySleepEvents.AllowSettingSpawn callback : callbacks) {
            if (!callback.allowSettingSpawn(player, sleepingPos)) {
               return false;
            }
         }

         return true;
      }
   );
   public static final Event<EntitySleepEvents.SetBedOccupationState> SET_BED_OCCUPATION_STATE = EventFactory.createArrayBacked(
      EntitySleepEvents.SetBedOccupationState.class, callbacks -> (entity, sleepingPos, bedState, occupied) -> {
         for (EntitySleepEvents.SetBedOccupationState callback : callbacks) {
            if (callback.setBedOccupationState(entity, sleepingPos, bedState, occupied)) {
               return true;
            }
         }

         return false;
      }
   );
   public static final Event<EntitySleepEvents.ModifyWakeUpPosition> MODIFY_WAKE_UP_POSITION = EventFactory.createArrayBacked(
      EntitySleepEvents.ModifyWakeUpPosition.class, callbacks -> (entity, sleepingPos, bedState, wakeUpPos) -> {
         for (EntitySleepEvents.ModifyWakeUpPosition callback : callbacks) {
            wakeUpPos = callback.modifyWakeUpPosition(entity, sleepingPos, bedState, wakeUpPos);
         }

         return wakeUpPos;
      }
   );

   private EntitySleepEvents() {
   }

   @FunctionalInterface
   public interface AllowBed {
      EventResult allowBed(LivingEntity var1, BlockPos var2, BlockState var3, boolean var4);
   }

   @FunctionalInterface
   public interface AllowNearbyMonsters {
      EventResult allowNearbyMonsters(Player var1, BlockPos var2, boolean var3);
   }

   @FunctionalInterface
   public interface AllowResettingTime {
      boolean allowResettingTime(Player var1);
   }

   @FunctionalInterface
   public interface AllowSettingSpawn {
      boolean allowSettingSpawn(Player var1, BlockPos var2);
   }

   @FunctionalInterface
   public interface AllowSleepTime {
      EventResult allowSleepTime(Player var1, BlockPos var2, boolean var3);
   }

   @FunctionalInterface
   public interface AllowSleeping {
      @Nullable BedSleepingProblem allowSleep(Player var1, BlockPos var2);
   }

   @FunctionalInterface
   public interface ModifySleepingDirection {
      @Nullable Direction modifySleepDirection(LivingEntity var1, BlockPos var2, @Nullable Direction var3);
   }

   @FunctionalInterface
   public interface ModifyWakeUpPosition {
      @Nullable Vec3 modifyWakeUpPosition(LivingEntity var1, BlockPos var2, BlockState var3, @Nullable Vec3 var4);
   }

   @FunctionalInterface
   public interface SetBedOccupationState {
      boolean setBedOccupationState(LivingEntity var1, BlockPos var2, BlockState var3, boolean var4);
   }

   @FunctionalInterface
   public interface StartSleeping {
      void onStartSleeping(LivingEntity var1, BlockPos var2);
   }

   @FunctionalInterface
   public interface StopSleeping {
      void onStopSleeping(LivingEntity var1, BlockPos var2);
   }
}
