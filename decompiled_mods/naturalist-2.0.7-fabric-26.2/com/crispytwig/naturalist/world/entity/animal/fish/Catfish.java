package com.crispytwig.naturalist.world.entity.animal.fish;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistEntityTypeTags;
import com.crispytwig.naturalist.world.entity.FishSwimTilt;
import com.crispytwig.naturalist.world.entity.HuntingAnimal;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Catfish extends AbstractFish implements HuntingAnimal, DataDrivenVariantAnimal {
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Catfish.class, EntityDataSerializers.STRING);
   private int huntingCooldown;
   private static final int EAT_DELAY_TICKS = 8;
   private Bass pendingPrey;
   private int eatTimer;
   public final SmoothAnimationState swimAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState flopAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState biteAnimationState = SmoothAnimationState.instant();
   public final FishSwimTilt swimTilt = new FishSwimTilt();

   public Catfish(EntityType<? extends AbstractFish> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 1000, 5, 0.02F, 0.1F, false);
      this.lookControl = new SmoothSwimmingLookControl(this, 5);
   }

   public static @NotNull Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.ATTACK_DAMAGE, 1.0);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return distanceToClosestPlayer > 16384.0 && super.removeWhenFarAway(distanceToClosestPlayer);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/catfish.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   @Override
   public int getHuntingCooldown() {
      return this.huntingCooldown;
   }

   @Override
   public void setHuntingCooldown(int ticks) {
      this.huntingCooldown = ticks;
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      this.saveHuntingCooldown(output);
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.loadHuntingCooldown(input);
   }

   @NotNull
   public ItemStack getBucketItemStack() {
      return new ItemStack((ItemLike)NaturalistRegistry.CATFISH_BUCKET.get());
   }

   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      if (spawnType != EntitySpawnReason.BUCKET) {
         this.selectVariantForSpawn(level);
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Player.class, 6.0F, 1.0, 1.5));
      this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Axolotl.class, 6.0F, 1.0, 1.5));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.4, false) {
         public boolean canUse() {
            return super.canUse() && !Catfish.this.isBaby();
         }
      });
      this.targetSelector
         .addGoal(
            1,
            new NearestAttackableTargetGoal(
               this, WaterAnimal.class, 10, true, false, (entity, level) -> this.canHunt() && entity.is(NaturalistEntityTypeTags.CATFISH_HOSTILES)
            )
         );
   }

   public boolean killedEntity(@NotNull ServerLevel level, @NotNull LivingEntity killed, @NotNull DamageSource source) {
      boolean result = super.killedEntity(level, killed, source);
      if (result) {
         this.startHuntingCooldown();
      }

      return result;
   }

   public boolean doHurtTarget(@NotNull ServerLevel level, @NotNull Entity target) {
      if (!this.level().isClientSide() && target instanceof Bass prey && prey.isAlive() && this.pendingPrey == null) {
         this.pendingPrey = prey;
         this.eatTimer = 8;
         this.startHuntingCooldown();
         this.setTarget(null);
         return true;
      } else {
         return super.doHurtTarget(level, target);
      }
   }

   private void tickPendingEat() {
      if (this.pendingPrey != null) {
         if (!this.pendingPrey.isAlive()) {
            this.pendingPrey = null;
         } else {
            if (--this.eatTimer <= 0) {
               Bass.devour(this, this.pendingPrey, true);
               this.pendingPrey = null;
            }
         }
      }
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide()) {
         this.tickHuntingCooldown();
         this.tickPendingEat();
      }
   }

   @NotNull
   protected SoundEvent getFlopSound() {
      return NaturalistSoundEvents.CATFISH_FLOP.get();
   }

   protected SoundEvent getAmbientSound() {
      return null;
   }

   protected SoundEvent getDeathSound() {
      return SoundEvents.SALMON_DEATH;
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return SoundEvents.SALMON_HURT;
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
         this.swimTilt.tick(this);
      }
   }

   private void setupAnimationStates() {
      boolean inWater = this.isInWater();
      this.flopAnimationState.animateWhen(!inWater, this.tickCount);
      this.swimAnimationState.animateWhen(inWater, this.tickCount);
      this.biteAnimationState.animateWhen(this.swinging, this.tickCount);
   }

   public boolean canUsePortal(boolean allowPassengers) {
      return false;
   }
}
