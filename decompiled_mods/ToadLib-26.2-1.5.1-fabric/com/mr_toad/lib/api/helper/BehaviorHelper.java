package com.mr_toad.lib.api.helper;

import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.InventoryCarrier;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class BehaviorHelper {
   public static boolean isWithinDistance(Mob mob, LivingEntity target, double distance) {
      BlockPos blockPos = target.blockPosition();
      BlockPos blockPos1 = mob.blockPosition();
      return blockPos1.closerThan(blockPos, distance);
   }

   public static boolean tickConditionsInvolved(ServerLevel serverWorld, LivingEntity owner, long l0) {
      return tickConditionsInvolved(serverWorld, owner, l0, 5.0F, 0.5F, 1);
   }

   public static boolean tickConditionsInvolved(ServerLevel serverWorld, LivingEntity owner, long l0, float dist, float speed, int walkCompletionRange) {
      Optional<LivingEntity> optional = owner.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET);
      if (optional.isEmpty()) {
         return false;
      }

      LivingEntity entity = optional.get();
      if (!(owner.distanceTo(entity) > dist)) {
         BehaviorUtils.setWalkAndLookTargetMemories(owner, entity, speed, walkCompletionRange);
         if (entity instanceof Villager villager && owner instanceof Villager ov) {
            ov.gossip(serverWorld, villager, l0);
         }

         return true;
      } else {
         return false;
      }
   }

   public static <E extends LivingEntity & InventoryCarrier> void throwQuarterStack(E entity, Set<Item> items, Vec3 vec) {
      throwCounted(entity, items, vec, 4);
   }

   public static <E extends LivingEntity & InventoryCarrier> void throwHalfStack(E entity, Set<Item> items, Vec3 vec) {
      throwCounted(entity, items, vec, 2);
   }

   public static <E extends LivingEntity & InventoryCarrier> void throwCounted(E entity, Set<Item> items, Vec3 vec, int divider) {
      SimpleContainer simpleInventory = entity.getInventory();
      ItemStack itemstack = ItemStack.EMPTY;

      for (int i = 0; i < simpleInventory.getContainerSize(); i++) {
         ItemStack itemStack1 = simpleInventory.getItem(i);
         if (!itemStack1.isEmpty()) {
            Item item = itemStack1.getItem();
            if (items.contains(item)) {
               int j;
               if (itemStack1.getCount() > itemStack1.getMaxStackSize() / 2) {
                  j = itemStack1.getCount() / divider;
               } else {
                  if (itemStack1.getCount() <= 24) {
                     continue;
                  }

                  j = itemStack1.getCount() - 24;
               }

               itemStack1.shrink(j);
               itemstack = new ItemStack(item, j);
               break;
            }
         }
      }

      if (!itemstack.isEmpty()) {
         BehaviorUtils.throwItem(entity, itemstack, vec);
      }
   }
}
