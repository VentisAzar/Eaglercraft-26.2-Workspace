package com.crispytwig.naturalist.world.entity.ai.goal;

import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Animal;
import org.jetbrains.annotations.Nullable;

public class DistancedFollowParentGoal extends Goal {
   protected final Animal animal;
   @Nullable
   protected Animal parent;
   private final double speedModifier;
   private int timeToRecalcPath;
   protected final double horizontalScanRange;
   protected final double verticalScanRange;
   protected final double followDistanceThreshold;

   public DistancedFollowParentGoal(Animal animal, double speedModifier, double horizontalScanRange, double verticalScanRange, double followDistanceThreshold) {
      this.animal = animal;
      this.speedModifier = speedModifier;
      this.horizontalScanRange = horizontalScanRange;
      this.verticalScanRange = verticalScanRange;
      this.followDistanceThreshold = followDistanceThreshold;
   }

   private boolean isTamed() {
      return this.animal instanceof TamableAnimal tamable && tamable.isTame();
   }

   public boolean canUse() {
      if (this.animal.getAge() < 0 && !this.isTamed()) {
         List<? extends Animal> adults = this.animal
            .level()
            .getEntitiesOfClass(
               this.animal.getClass(), this.animal.getBoundingBox().inflate(this.horizontalScanRange, this.verticalScanRange, this.horizontalScanRange)
            );
         Animal parent = null;
         double distance = Double.MAX_VALUE;

         for (Animal adult : adults) {
            if (adult.getAge() >= 0) {
               double distanceToAdult = this.animal.distanceToSqr(adult);
               if (!(distanceToAdult > distance)) {
                  distance = distanceToAdult;
                  parent = adult;
               }
            }
         }

         if (parent == null) {
            return false;
         }

         if (distance < Mth.square(this.followDistanceThreshold)) {
            return false;
         }

         this.parent = parent;
         return true;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.animal.getAge() >= 0 || this.isTamed()) {
         return false;
      }

      assert this.parent != null;
      if (!this.parent.isAlive()) {
         return false;
      }

      double distanceToParent = this.animal.distanceToSqr(this.parent);
      return !(distanceToParent < Mth.square(this.followDistanceThreshold)) && !(distanceToParent > 256.0);
   }

   public void start() {
      this.timeToRecalcPath = 0;
   }

   public void stop() {
      this.parent = null;
   }

   public void tick() {
      if (--this.timeToRecalcPath <= 0) {
         this.timeToRecalcPath = this.adjustedTickDelay(10);
         assert this.parent != null;
         this.animal.getNavigation().moveTo(this.parent, this.speedModifier);
      }
   }
}
