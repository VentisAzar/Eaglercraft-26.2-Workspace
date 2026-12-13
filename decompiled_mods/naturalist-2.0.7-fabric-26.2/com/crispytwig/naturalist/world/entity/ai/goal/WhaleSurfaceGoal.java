package com.crispytwig.naturalist.world.entity.ai.goal;

import com.crispytwig.naturalist.world.entity.animal.whale.Whale;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;

public class WhaleSurfaceGoal extends Goal {
   private static final int MAX_RUN_TICKS = 600;
   private static final int SKIM_TICKS = 60;
   private static final float BREACH_CHANCE = 0.3F;
   private final Whale whale;
   private long nextAllowedTick;
   private int runTicks;
   private int broachTicks;
   private int lungeTicks;
   private int surfaceY;
   private boolean breach;
   private boolean lunged;

   public WhaleSurfaceGoal(Whale whale) {
      this.whale = whale;
      this.nextAllowedTick = 200 + whale.getRandom().nextInt(400);
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public boolean canUse() {
      if (this.whale.isInWater() && !this.whale.isDiving() && this.whale.tickCount >= this.nextAllowedTick) {
         this.surfaceY = this.findSurfaceAbove();
         return this.surfaceY != Integer.MIN_VALUE;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.runTicks >= 600 || this.broachTicks >= 60) {
         return false;
      } else if (this.lunged) {
         return this.lungeTicks >= 60 ? false : this.lungeTicks < 10 || !this.whale.isInWater() || this.whale.getDeltaMovement().y > 0.0;
      } else if (!this.whale.isGrindingTerrain() && this.whale.isInWater()) {
         this.surfaceY = this.findSurfaceAbove();
         return this.surfaceY != Integer.MIN_VALUE;
      } else {
         return false;
      }
   }

   public void start() {
      this.runTicks = 0;
      this.broachTicks = 0;
      this.lungeTicks = 0;
      this.lunged = false;
      this.breach = this.whale.getRandom().nextFloat() < 0.3F;
      this.whale.getNavigation().stop();
   }

   public void stop() {
      if (this.lunged && this.whale.isInWater()) {
         this.splash();
      }

      this.nextAllowedTick = this.whale.tickCount
         + (this.broachTicks <= 0 && !this.lunged ? 150 + this.whale.getRandom().nextInt(150) : 600 + this.whale.getRandom().nextInt(900));
   }

   public void tick() {
      this.runTicks++;
      if (this.lunged) {
         this.lungeTicks++;
      } else {
         Vec3 forward = Vec3.directionFromRotation(0.0F, this.whale.yBodyRot);
         if (this.breach && this.surfaceY - (this.whale.getY() + this.whale.getBbHeight()) < 2.0) {
            if (this.whale.level().isWaterAt(BlockPos.containing(this.whale.position().add(forward.scale(12.0))))) {
               this.whale.setDeltaMovement(forward.x * 0.6, 0.85, forward.z * 0.6);
               this.lunged = true;
               return;
            }

            this.breach = false;
         }

         if (this.whale.canSpray()) {
            this.broachTicks++;
         }

         double wantedY = this.surfaceY - this.whale.getBbHeight() + 0.1;
         double diff = wantedY - this.whale.getY();
         if (Math.abs(diff) < 1.0) {
            Vec3 dm = this.whale.getDeltaMovement();
            this.whale.setDeltaMovement(dm.x, Mth.clamp(diff * 0.15, -0.06, 0.06), dm.z);
            wantedY = this.whale.getY();
         }

         this.whale.getMoveControl().setWantedPosition(this.whale.getX() + forward.x * 10.0, wantedY, this.whale.getZ() + forward.z * 10.0, 1.2);
      }
   }

   private int findSurfaceAbove() {
      MutableBlockPos pos = BlockPos.containing(this.whale.getX(), this.whale.getY() + this.whale.getBbHeight(), this.whale.getZ()).mutable();

      for (int i = 0; i < 48; i++) {
         if (!this.whale.level().isWaterAt(pos)) {
            return this.whale.level().getBlockState(pos).isAir() ? pos.getY() : Integer.MIN_VALUE;
         }

         pos.move(0, 1, 0);
      }

      return Integer.MIN_VALUE;
   }

   private void splash() {
      if (this.whale.level() instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(
            ParticleTypes.SPLASH, this.whale.getX(), this.whale.getY() + this.whale.getBbHeight() * 0.5, this.whale.getZ(), 80, 2.5, 0.4, 2.5, 0.2
         );
      }

      this.whale.playSound(SoundEvents.GENERIC_SPLASH, 2.0F, 0.6F);
   }
}
