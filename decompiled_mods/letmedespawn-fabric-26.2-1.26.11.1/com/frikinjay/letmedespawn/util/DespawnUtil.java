package com.frikinjay.letmedespawn.util;

import com.frikinjay.almanac.util.EntityEquipmentTracker;
import com.frikinjay.almanac.util.EntityUtil;
import com.frikinjay.letmedespawn.Constants;
import com.frikinjay.letmedespawn.mixin.MobAccessor;
import com.frikinjay.letmedespawn.mixin.TrialSpawnerStateDataAccessor;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

public class DespawnUtil {
   private static final int TRIAL_TRACKING_DISTANCE = 47;

   public static boolean keepsPickupPersistence(Mob mob) {
      return mob.hasCustomName() || Constants.config.isListedMob(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()));
   }

   public static void onItemEquipped(Mob mob, EquipmentSlot slot, boolean wasPersistent) {
      if (!mob.getItemBySlot(slot).isEmpty()) {
         EntityEquipmentTracker.markSlotAsPicked(mob, slot);
         ((MobAccessor)mob).setPersistenceRequiredField(wasPersistent || keepsPickupPersistence(mob));
      }
   }

   public static boolean holdsPersistenceEnabler(Mob mob) {
      Set<?> enablers = Constants.config.getPersistenceEnablerIds();
      if (!enablers.isEmpty() && EntityEquipmentTracker.hasAnyPickedEquipment(mob)) {
         for (EquipmentSlot slot : EntityEquipmentTracker.SLOTS) {
            if (EntityEquipmentTracker.isSlotPicked(mob, slot)) {
               ItemStack stack = mob.getItemBySlot(slot);
               if (!stack.isEmpty() && enablers.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static void dropOnDespawn(Mob mob) {
      EntityUtil.dropEquipmentOnDiscard(mob);
      if (mob instanceof EnderMan enderman && enderman.level() instanceof ServerLevel level) {
         BlockState carried = enderman.getCarriedBlock();
         if (carried != null) {
            ItemStack block = new ItemStack(carried.getBlock().asItem());
            if (!block.isEmpty()) {
               enderman.spawnAtLocation(level, block);
            }

            enderman.setCarriedBlock(null);
         }
      }
   }

   public static boolean isCountedByTrialSpawner(Mob mob) {
      DespawnTracked tracked = (DespawnTracked)mob;
      if (tracked.letmedespawn$isFromTrialSpawner() && !tracked.letmedespawn$isReleasedByTrialSpawner()) {
         if (mob.level() instanceof ServerLevel level) {
            BlockPos pos = tracked.letmedespawn$getTrialSpawnerPos();
            if (pos == null) {
               if (!isTrialAreaLoaded(level, mob)) {
                  return true;
               }

               pos = findCountingTrialSpawner(level, mob);
               if (pos == null) {
                  tracked.letmedespawn$releaseFromTrialSpawner();
                  return false;
               }

               tracked.letmedespawn$setTrialSpawnerPos(pos);
            }

            if (!level.isLoaded(pos)) {
               return true;
            }

            if (countsTrialMob(level, pos, mob.getUUID())) {
               return true;
            }

            tracked.letmedespawn$releaseFromTrialSpawner();
            return false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static boolean countsTrialMob(ServerLevel level, BlockPos pos, UUID id) {
      return level.getBlockEntity(pos) instanceof TrialSpawnerBlockEntity spawner
         && ((TrialSpawnerStateDataAccessor)spawner.getTrialSpawner().getStateData()).letmedespawn$getCurrentMobs().contains(id);
   }

   private static int trialChunkRadius() {
      return 3;
   }

   private static boolean isTrialAreaLoaded(ServerLevel level, Mob mob) {
      int chunkX = SectionPos.blockToSectionCoord(mob.getBlockX());
      int chunkZ = SectionPos.blockToSectionCoord(mob.getBlockZ());
      int radius = trialChunkRadius();

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dz = -radius; dz <= radius; dz++) {
            if (level.getChunkSource().getChunkNow(chunkX + dx, chunkZ + dz) == null) {
               return false;
            }
         }
      }

      return true;
   }

   private static BlockPos findCountingTrialSpawner(ServerLevel level, Mob mob) {
      int chunkX = SectionPos.blockToSectionCoord(mob.getBlockX());
      int chunkZ = SectionPos.blockToSectionCoord(mob.getBlockZ());
      int radius = trialChunkRadius();
      UUID id = mob.getUUID();

      for (int dx = -radius; dx <= radius; dx++) {
         for (int dz = -radius; dz <= radius; dz++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX + dx, chunkZ + dz);
            if (chunk != null) {
               for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                  if (blockEntity instanceof TrialSpawnerBlockEntity && countsTrialMob(level, blockEntity.getBlockPos(), id)) {
                     return blockEntity.getBlockPos();
                  }
               }
            }
         }
      }

      return null;
   }
}
