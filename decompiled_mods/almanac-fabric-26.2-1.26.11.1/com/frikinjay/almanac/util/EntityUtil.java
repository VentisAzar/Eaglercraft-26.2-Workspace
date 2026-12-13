package com.frikinjay.almanac.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public class EntityUtil {
   public static void dropEquipmentOnDiscard(LivingEntity entity) {
      if (entity.level() instanceof ServerLevel serverLevel && entity instanceof Mob mob) {
         if (EntityEquipmentTracker.hasAnyPickedEquipment(mob)) {
            for (EquipmentSlot equipmentSlot : EntityEquipmentTracker.SLOTS) {
               if (EntityEquipmentTracker.isSlotPicked(mob, equipmentSlot)) {
                  ItemStack itemStack = entity.getItemBySlot(equipmentSlot);
                  if (!itemStack.isEmpty() && !EnchantmentHelper.has(itemStack, EnchantmentEffectComponents.PREVENT_EQUIPMENT_DROP)) {
                     entity.spawnAtLocation(serverLevel, itemStack);
                     entity.setItemSlot(equipmentSlot, ItemStack.EMPTY);
                  }

                  EntityEquipmentTracker.clearSlot(mob, equipmentSlot);
               }
            }
         }
      }
   }
}
