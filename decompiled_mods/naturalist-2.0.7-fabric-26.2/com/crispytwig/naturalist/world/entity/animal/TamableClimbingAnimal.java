package com.crispytwig.naturalist.world.entity.animal;

import com.crispytwig.naturalist.world.entity.ai.navigation.BetterWallClimberNavigation;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public abstract class TamableClimbingAnimal extends TamableAnimal {
   private static final EntityDataAccessor<Byte> CLIMB_FLAG = SynchedEntityData.defineId(TamableClimbingAnimal.class, EntityDataSerializers.BYTE);

   protected TamableClimbingAnimal(@NotNull EntityType<? extends TamableAnimal> entityType, @NotNull Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(CLIMB_FLAG, (byte)0);
   }

   @NotNull
   protected PathNavigation createNavigation(@NotNull Level level) {
      return new BetterWallClimberNavigation(this, level);
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide()) {
         this.setClimbing(this.horizontalCollision);
      }

      if (this.horizontalCollision && this.onClimbable()) {
         this.setDeltaMovement(this.getDeltaMovement().x, this.getDeltaMovement().y * this.getClimbSpeedMultiplier(), this.getDeltaMovement().z);
      }
   }

   public boolean onClimbable() {
      return this.isClimbing();
   }

   public boolean isClimbing() {
      return ((Byte)this.entityData.get(CLIMB_FLAG) & 1) != 0;
   }

   public void setClimbing(boolean climbing) {
      byte flag = (Byte)this.entityData.get(CLIMB_FLAG);
      if (climbing) {
         flag = (byte)(flag | 1);
      } else {
         flag = (byte)(flag & -2);
      }

      this.entityData.set(CLIMB_FLAG, flag);
   }

   protected float getJumpPower() {
      return 0.0F;
   }

   protected float getClimbSpeedMultiplier() {
      return 1.0F;
   }
}
