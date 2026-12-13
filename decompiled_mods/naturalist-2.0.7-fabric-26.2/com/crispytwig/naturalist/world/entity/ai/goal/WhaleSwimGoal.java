package com.crispytwig.naturalist.world.entity.ai.goal;

import com.crispytwig.naturalist.world.entity.animal.whale.Whale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class WhaleSwimGoal extends RandomSwimmingGoal {
   private static final float FRONT_ANGLE = 45.0F;
   private static final double ARRIVE_DIST_SQR = 16.0;
   private static final int STUCK_CHECKS = 40;
   private static final int MAX_LEG_CHECKS = 300;
   private final Whale whale;
   private Vec3 targetPos;
   private Vec3 lastPos = Vec3.ZERO;
   private int stuckChecks;
   private int legChecks;

   public WhaleSwimGoal(Whale whale, double speedModifier, int interval) {
      super(whale, speedModifier, interval);
      this.whale = whale;
   }

   public boolean canUse() {
      if (!this.forceTrigger && this.mob.getRandom().nextInt(reducedTickDelay(this.interval)) != 0) {
         return false;
      }

      Vec3 pos = this.getPosition();
      if (pos == null) {
         return false;
      }

      this.wantedX = pos.x;
      this.wantedY = pos.y;
      this.wantedZ = pos.z;
      this.forceTrigger = false;
      this.targetPos = pos;
      this.lastPos = this.whale.position();
      this.stuckChecks = 0;
      this.legChecks = 0;
      return true;
   }

   public boolean canContinueToUse() {
      if (++this.legChecks > 300) {
         return false;
      } else {
         Vec3 now = this.whale.position();
         this.stuckChecks = now.distanceToSqr(this.lastPos) < 0.0025 ? this.stuckChecks + 1 : 0;
         this.lastPos = now;
         if (this.stuckChecks > 40) {
            return false;
         } else {
            return this.targetPos != null && now.distanceToSqr(this.targetPos) < 16.0 ? false : !this.mob.getNavigation().isDone();
         }
      }
   }

   @Nullable
   protected Vec3 getPosition() {
      if (this.whale.getRandom().nextFloat() < 0.7F) {
         Vec3 ahead = this.findPositionAhead();
         if (ahead != null) {
            return ahead;
         }
      }

      for (int i = 0; i < 12; i++) {
         Vec3 pos = BehaviorUtils.getRandomSwimmablePos(this.mob, 24, 8);
         if (pos != null && this.isOpenWater(pos)) {
            return pos;
         }
      }

      return this.keepSubmerged(BehaviorUtils.getRandomSwimmablePos(this.mob, 24, 8));
   }

   @Nullable
   private Vec3 keepSubmerged(@Nullable Vec3 pos) {
      return pos != null && !this.whale.level().isWaterAt(BlockPos.containing(pos).above(3)) ? pos.add(0.0, -3.0, 0.0) : pos;
   }

   @Nullable
   private Vec3 findPositionAhead() {
      Vec3 forward = Vec3.directionFromRotation(0.0F, this.whale.yBodyRot);

      for (int i = 0; i < 10; i++) {
         Vec3 pos = this.whale
            .position()
            .add(
               forward.yRot((this.whale.getRandom().nextFloat() * 2.0F - 1.0F) * 45.0F * (float) (Math.PI / 180.0))
                  .scale(14.0 + this.whale.getRandom().nextFloat() * 8.0)
            )
            .add(0.0, -8.0 + this.whale.getRandom().nextFloat() * 12.0, 0.0);
         if (this.isOpenWater(pos)) {
            return pos;
         }
      }

      return null;
   }

   private boolean isOpenWater(Vec3 pos) {
      BlockPos center = BlockPos.containing(pos);
      return this.whale.level().isWaterAt(center)
         && this.whale.level().isWaterAt(center.above(3))
         && this.whale.level().isWaterAt(center.below())
         && this.whale.level().isWaterAt(center.offset(2, 0, 0))
         && this.whale.level().isWaterAt(center.offset(-2, 0, 0))
         && this.whale.level().isWaterAt(center.offset(0, 0, 2))
         && this.whale.level().isWaterAt(center.offset(0, 0, -2));
   }
}
