package com.crispytwig.naturalist.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public interface HuntingAnimal {
   int HUNTING_COOLDOWN_TICKS = 2400;
   String HUNTING_COOLDOWN_TAG = "HuntingCooldown";

   int getHuntingCooldown();

   void setHuntingCooldown(int var1);

   default boolean canHunt() {
      return this.getHuntingCooldown() <= 0;
   }

   default void startHuntingCooldown() {
      this.setHuntingCooldown(2400);
   }

   default void tickHuntingCooldown() {
      int cooldown = this.getHuntingCooldown();
      if (cooldown > 0) {
         this.setHuntingCooldown(cooldown - 1);
      }
   }

   default void saveHuntingCooldown(ValueOutput output) {
      output.putInt("HuntingCooldown", this.getHuntingCooldown());
   }

   default void loadHuntingCooldown(ValueInput input) {
      this.setHuntingCooldown(input.getIntOr("HuntingCooldown", 0));
   }

   default void saveHuntingCooldown(CompoundTag compound) {
      compound.putInt("HuntingCooldown", this.getHuntingCooldown());
   }

   default void loadHuntingCooldown(CompoundTag compound) {
      this.setHuntingCooldown(compound.getIntOr("HuntingCooldown", 0));
   }
}
