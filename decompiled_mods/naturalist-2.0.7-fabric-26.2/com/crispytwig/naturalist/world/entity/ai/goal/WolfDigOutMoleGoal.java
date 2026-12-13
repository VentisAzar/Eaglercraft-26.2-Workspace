package com.crispytwig.naturalist.world.entity.ai.goal;

import com.crispytwig.naturalist.world.entity.WolfMoleDigging;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.animal.mole.Mole;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public class WolfDigOutMoleGoal extends Goal {
   private static final int DIG_DURATION = 50;
   private static final double START_RANGE_SQR = 4.0;
   private static final double CONTINUE_RANGE_SQR = 6.25;
   private final Wolf wolf;
   private Mole mole;
   private BlockState ground;
   private int digTicks;

   public WolfDigOutMoleGoal(Wolf wolf) {
      this.wolf = wolf;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
   }

   public boolean canUse() {
      return this.wolf.getTarget() instanceof Mole target
         && target.isAlive()
         && target.canBeDugOut()
         && this.wolf.onGround()
         && this.wolf.distanceToSqr(target) <= 4.0;
   }

   public boolean canContinueToUse() {
      return this.digTicks < 50
         && this.mole != null
         && this.mole.isAlive()
         && this.mole.canBeDugOut()
         && this.wolf.getTarget() == this.mole
         && this.wolf.distanceToSqr(this.mole) <= 6.25;
   }

   public void start() {
      this.mole = (Mole)this.wolf.getTarget();
      this.digTicks = 0;
      this.ground = this.resolveGround();
      ((WolfMoleDigging)this.wolf).naturalist$setDiggingOutMole(true);
   }

   public void stop() {
      ((WolfMoleDigging)this.wolf).naturalist$setDiggingOutMole(false);
      this.wolf.getNavigation().stop();
      this.mole = null;
      this.digTicks = 0;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      NaturalistAnimal.freezeInPlace(this.wolf);
      this.wolf.getLookControl().setLookAt(this.mole.getX(), this.mole.getY(), this.mole.getZ());
      this.mole.holdForDigging();
      this.spawnDigEffects();
      if (++this.digTicks >= 50) {
         this.mole.popOut(this.wolf);
      }
   }

   private BlockState resolveGround() {
      BlockPos groundPos = this.mole.blockPosition().below();
      BlockState state = this.wolf.level().getBlockState(groundPos);
      return !state.isAir() && !state.getCollisionShape(this.wolf.level(), groundPos).isEmpty() ? state : Blocks.DIRT.defaultBlockState();
   }

   private void spawnDigEffects() {
      if (this.wolf.level() instanceof ServerLevel level) {
         double var10 = this.mole.getX();
         double y = this.mole.getY() + 0.1;
         double z = this.mole.getZ();
         if (this.digTicks % 5 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.ground), var10, y, z, 12, 0.2, 0.05, 0.2, 0.15);
         }

         if (this.digTicks % 4 == 0) {
            SoundType soundType = this.ground.getSoundType();
            float pitch = soundType.getPitch() * (0.7F + this.wolf.getRandom().nextFloat() * 0.2F);
            level.playSound(null, var10, y, z, soundType.getHitSound(), SoundSource.NEUTRAL, 0.9F, pitch);
         }
      }
   }
}
