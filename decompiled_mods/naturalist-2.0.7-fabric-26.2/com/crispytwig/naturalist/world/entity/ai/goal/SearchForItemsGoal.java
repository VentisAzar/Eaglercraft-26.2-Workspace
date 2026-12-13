package com.crispytwig.naturalist.world.entity.ai.goal;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class SearchForItemsGoal extends Goal {
   private final PathfinderMob mob;
   private final double speedModifier;
   private final double horizontalSearchRange;
   private final double verticalSearchRange;
   private final Predicate<ItemStack> itemPredicate;

   public SearchForItemsGoal(
      PathfinderMob mob, double speedModifier, Predicate<ItemStack> itemPredicate, double horizontalSearchRange, double verticalSearchRange
   ) {
      this.setFlags(EnumSet.of(Flag.MOVE));
      this.mob = mob;
      this.speedModifier = speedModifier;
      this.itemPredicate = itemPredicate;
      this.horizontalSearchRange = horizontalSearchRange;
      this.verticalSearchRange = verticalSearchRange;
   }

   public SearchForItemsGoal(PathfinderMob mob, double speedModifier, Ingredient ingredient, double horizontalSearchRange, double verticalSearchRange) {
      this(mob, speedModifier, ingredient::test, horizontalSearchRange, verticalSearchRange);
   }

   private List<ItemEntity> findItems() {
      return this.mob
         .level()
         .getEntitiesOfClass(
            ItemEntity.class,
            this.mob.getBoundingBox().inflate(this.horizontalSearchRange, this.verticalSearchRange, this.horizontalSearchRange),
            itemEntity -> this.itemPredicate.test(itemEntity.getItem())
         );
   }

   public boolean canUse() {
      if (!this.mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty()) {
         return false;
      }

      List<ItemEntity> list = this.findItems();
      return !list.isEmpty() && this.mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
   }

   public void tick() {
      List<ItemEntity> list = this.findItems();
      if (this.mob.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() && !list.isEmpty()) {
         this.mob.getNavigation().moveTo((Entity)list.getFirst(), this.speedModifier);
      }
   }

   public void start() {
      List<ItemEntity> list = this.findItems();
      if (!list.isEmpty()) {
         this.mob.getNavigation().moveTo((Entity)list.getFirst(), this.speedModifier);
      }
   }
}
