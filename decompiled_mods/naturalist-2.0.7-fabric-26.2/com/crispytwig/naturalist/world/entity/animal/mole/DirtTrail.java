package com.crispytwig.naturalist.world.entity.animal.mole;

import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;

public class DirtTrail extends Entity {
   private static final EntityDataAccessor<Boolean> SMALL = SynchedEntityData.defineId(DirtTrail.class, EntityDataSerializers.BOOLEAN);
   private static final int LIFETIME = 50;
   public final SmoothAnimationState spawnAnimationState = SmoothAnimationState.instant();

   public DirtTrail(EntityType<? extends DirtTrail> entityType, Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      builder.define(SMALL, false);
   }

   public boolean isSmall() {
      return (Boolean)this.entityData.get(SMALL);
   }

   public void setSmall(boolean small) {
      this.entityData.set(SMALL, small);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.spawnAnimationState.animateWhen(true, this.tickCount);
      } else if (this.level() instanceof ServerLevel serverLevel && this.tickCount >= 50) {
         double scale = this.isSmall() ? 0.6 : 1.0;
         serverLevel.sendParticles(
            new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()),
            this.getX(),
            this.getY() + 0.1 * scale,
            this.getZ(),
            this.isSmall() ? 12 : 20,
            0.25 * scale,
            0.05,
            0.25 * scale,
            0.05
         );
         this.discard();
      }
   }

   public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
      return false;
   }

   public boolean shouldBeSaved() {
      return false;
   }

   protected void readAdditionalSaveData(@NotNull ValueInput input) {
   }

   protected void addAdditionalSaveData(@NotNull ValueOutput output) {
   }
}
