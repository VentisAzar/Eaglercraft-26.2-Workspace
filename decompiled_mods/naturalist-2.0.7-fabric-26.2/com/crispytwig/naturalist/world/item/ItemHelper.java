package com.crispytwig.naturalist.world.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ItemHelper {
   public static void spawnItemOnEntity(@NotNull LivingEntity entity, ItemStack stack) {
      Level level = entity.level();
      if (entity instanceof Player player) {
         if (!player.getInventory().add(stack)) {
            player.drop(stack, true, false);
         }
      } else {
         ItemEntity itemEntity = new ItemEntity(level, entity.getX(), entity.getY() + 0.5, entity.getZ(), stack);
         itemEntity.setPickUpDelay(0);
         itemEntity.setDeltaMovement(itemEntity.getDeltaMovement().multiply(0.0, 1.0, 0.0));
         level.addFreshEntity(itemEntity);
      }
   }
}
