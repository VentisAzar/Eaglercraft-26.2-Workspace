package com.crispytwig.naturalist.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;

public class SmoothFloatGoal extends Goal {
   private final Mob mob;

   public SmoothFloatGoal(Mob mob) {
      this.mob = mob;
      this.setFlags(EnumSet.of(Flag.JUMP));
      mob.getNavigation().setCanFloat(true);
   }

   public boolean canUse() {
      return this.mob.isInWater() && this.mob.getFluidHeight(FluidTags.WATER) > this.mob.getFluidJumpThreshold() || this.mob.isInLava();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      if (this.mob.isInWater() && this.mob.getFluidHeight(FluidTags.WATER) > this.mob.getFluidJumpThreshold() + 0.1) {
         Vec3 movement = this.mob.getDeltaMovement();
         if (movement.y < 0.05) {
            this.mob.setDeltaMovement(movement.x, Math.min(movement.y + 0.02, 0.05), movement.z);
         }
      }
   }

   public void start() {
      this.mob.setNoGravity(true);
   }

   public void stop() {
      this.mob.setNoGravity(false);
   }
}
