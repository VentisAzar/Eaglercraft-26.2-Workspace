package com.mr_toad.lib.api.entity.ai.goal;

import it.unimi.dsi.fastutil.doubles.DoublePredicate;
import java.util.List;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

public class MobFollowAdultMobGoal extends Goal {
   protected final Mob child;
   @Nullable
   private Mob parent;
   @Nullable
   private final Class<? extends Mob> outerClassOfParent;
   private int timeToRecalcPath;
   private final double speedModifier;
   private final DoublePredicate distPredicate;

   public MobFollowAdultMobGoal(Mob child, @Nullable Class<? extends Mob> outerClassOfParent, double speedModifier, DoublePredicate distPredicate) {
      this.child = child;
      this.outerClassOfParent = outerClassOfParent;
      this.speedModifier = speedModifier;
      this.distPredicate = distPredicate;
   }

   public boolean canUse() {
      if (!this.child.isBaby()) {
         return false;
      }

      Mob monster = null;
      double d0 = Double.MAX_VALUE;

      for (Mob monster01 : this.getParentList()) {
         if (!monster01.isBaby()) {
            double d1 = this.child.distanceTo(monster01);
            if (!(d1 > d0)) {
               d0 = d1;
               monster = monster01;
            }
         }
      }

      if (monster == null) {
         return false;
      }

      if (d0 < 11.0) {
         return false;
      }

      this.parent = monster;
      return true;
   }

   public boolean canContinueToUse() {
      if (!this.child.isBaby() || this.parent == null) {
         return false;
      }

      if (!this.parent.isAlive()) {
         return false;
      }

      double d0 = this.child.distanceTo(this.parent);
      return this.distPredicate.test(d0);
   }

   public void start() {
      this.timeToRecalcPath = 0;
   }

   public void stop() {
      this.parent = null;
   }

   public void tick() {
      if (--this.timeToRecalcPath <= 0 && this.parent != null) {
         this.timeToRecalcPath = this.adjustedTickDelay(10);
         this.child.getNavigation().moveTo(this.parent, this.speedModifier);
      }
   }

   public <E extends Mob> List<E> getParentList() {
      boolean isNull = this.outerClassOfParent == null;
      List<E> list;
      if (isNull) {
         list = this.child.level().getEntitiesOfClass(this.child.getClass(), this.child.getBoundingBox().inflate(8.0, 4.0, 8.0), e -> true);
      } else {
         list = this.child.level().getEntitiesOfClass(this.outerClassOfParent, this.child.getBoundingBox().inflate(8.0, 4.0, 8.0), e -> true);
      }

      return list;
   }
}
