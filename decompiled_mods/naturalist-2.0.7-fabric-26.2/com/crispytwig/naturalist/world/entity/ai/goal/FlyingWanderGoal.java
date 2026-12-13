package com.crispytwig.naturalist.world.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;

public class FlyingWanderGoal extends Goal {
   protected final PathfinderMob mob;

   public FlyingWanderGoal(PathfinderMob mob) {
      this.setFlags(EnumSet.of(Flag.MOVE));
      this.mob = mob;
   }

   public boolean canUse() {
      return this.mob.getNavigation().isDone() && this.mob.getRandom().nextInt(10) == 0;
   }

   public boolean canContinueToUse() {
      return this.mob.getNavigation().isInProgress();
   }

   public void start() {
      Vec3 vec3 = this.findPos();
      if (vec3 != null) {
         this.mob.getNavigation().moveTo(this.mob.getNavigation().createPath(BlockPos.containing(vec3), 1), 1.0);
      }
   }

   public Vec3 findPos() {
      Vec3 vec32 = this.mob.getViewVector(0.0F);
      Vec3 vec33 = HoverRandomPos.getPos(this.mob, 8, 7, vec32.x, vec32.z, (float) (Math.PI / 2), 3, 1);
      return vec33 != null ? vec33 : AirAndWaterRandomPos.getPos(this.mob, 8, 4, -2, vec32.x, vec32.z, (float) (Math.PI / 2));
   }
}
