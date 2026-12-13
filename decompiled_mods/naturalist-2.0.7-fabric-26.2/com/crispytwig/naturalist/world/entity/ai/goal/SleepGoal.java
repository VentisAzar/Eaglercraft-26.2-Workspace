package com.crispytwig.naturalist.world.entity.ai.goal;

import com.crispytwig.naturalist.world.entity.SleepingAnimal;
import java.util.EnumSet;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class SleepGoal<E extends PathfinderMob & SleepingAnimal> extends Goal {
   private final E mob;

   public SleepGoal(E mob) {
      this.setFlags(EnumSet.of((E)Flag.MOVE, (E)Flag.LOOK, (E)Flag.JUMP));
      this.mob = mob;
   }

   public boolean canUse() {
      return this.mob.xxa == 0.0F && this.mob.yya == 0.0F && this.mob.zza == 0.0F ? this.mob.canSleep() || this.mob.isSleeping() : false;
   }

   public boolean canContinueToUse() {
      return this.mob.canSleep();
   }

   public void start() {
      this.mob.setJumping(false);
      this.mob.setSleeping(true);
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().setWantedPosition(this.mob.getX(), this.mob.getY(), this.mob.getZ(), 0.0);
   }

   public void stop() {
      this.mob.setSleeping(false);
   }
}
