package com.crispytwig.naturalist.world.entity.ai.goal;

import com.crispytwig.naturalist.world.entity.HidingAnimal;
import java.util.EnumSet;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public class HideGoal<T extends Mob & HidingAnimal> extends Goal {
   private final T mob;

   public HideGoal(T mob) {
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      this.mob = mob;
   }

   public boolean canUse() {
      return this.mob.canHide();
   }

   public void start() {
      this.mob.setJumping(false);
      this.mob.getNavigation().stop();
      this.mob.getMoveControl().setWantedPosition(this.mob.getX(), this.mob.getY(), this.mob.getZ(), 0.0);
   }
}
