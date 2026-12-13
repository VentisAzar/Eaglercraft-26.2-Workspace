package com.crispytwig.naturalist.world.entity.animal.fish;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistMobVariants;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.world.entity.AnimationSoundPlayer;
import com.crispytwig.naturalist.world.entity.AnimationSoundTrack;
import com.crispytwig.naturalist.world.entity.FishSwimTilt;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.entity.variant.MobVariant;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Ray extends AbstractFish implements DataDrivenVariantAnimal {
   public static final String[] VARIANT_NAMES = new String[]{"eagle_ray", "mobula_ray", "stingray"};
   private static final ResourceKey<MobVariant> DEFAULT_VARIANT = NaturalistMobVariants.createKey(NaturalistMobVariants.registryFor("ray"), "eagle_ray");
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Ray.class, EntityDataSerializers.STRING);
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState swimAnimationState = new SmoothAnimationState();
   private static final AnimationSoundTrack SWIM_SOUNDS = AnimationSoundTrack.builder(6.0833F, true)
      .at(0.0F, NaturalistSoundEvents.RAY_SWIM, 0.3F, 1.0F)
      .at(1.0F, NaturalistSoundEvents.RAY_SWIM, 0.3F, 1.0F)
      .at(2.25F, NaturalistSoundEvents.RAY_SWIM, 0.3F, 1.0F)
      .at(3.5F, NaturalistSoundEvents.RAY_SWIM, 0.3F, 1.0F)
      .build();
   private final AnimationSoundPlayer animationSounds = new AnimationSoundPlayer().add(this.swimAnimationState, SWIM_SOUNDS);
   private static final float FIN_LAG = 0.15F;
   private static final float TAIL_LAG = 0.09F;
   public final FishSwimTilt swimTilt = new FishSwimTilt();
   public float finLag;
   public float finLagO;
   public float tailLag;
   public float tailLagO;

   public Ray(EntityType<? extends AbstractFish> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new SmoothSwimmingMoveControl(this, 1000, 5, 0.02F, 0.1F, false);
      this.lookControl = new SmoothSwimmingLookControl(this, 5);
   }

   public static @NotNull Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 14.0).add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.MOVEMENT_SPEED, 1.0);
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return distanceToClosestPlayer > 16384.0 && super.removeWhenFarAway(distanceToClosestPlayer);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, DEFAULT_VARIANT.identifier().toString());
   }

   @Override
   public ResourceKey<MobVariant> getDefaultVariant() {
      return DEFAULT_VARIANT;
   }

   @Override
   public String[] getLegacyVariantNames() {
      return VARIANT_NAMES;
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/ray/eagle_ray.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData
   ) {
      if (reason != EntitySpawnReason.BUCKET) {
         this.selectVariantForSpawn(level);
      }

      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public void saveToBucketTag(@NotNull ItemStack stack) {
      super.saveToBucketTag(stack);
      CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, this::saveVariant);
      CompoundTag custom = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      this.saveVariant(custom);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
   }

   public void loadFromBucketTag(@NotNull CompoundTag tag) {
      super.loadFromBucketTag(tag);
      this.loadVariant(tag);
   }

   @NotNull
   public ItemStack getBucketItemStack() {
      return new ItemStack((ItemLike)NaturalistRegistry.RAY_BUCKET.get());
   }

   @NotNull
   protected SoundEvent getFlopSound() {
      return NaturalistSoundEvents.CATFISH_FLOP.get();
   }

   protected SoundEvent getAmbientSound() {
      return NaturalistSoundEvents.RAY_IDLE.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return NaturalistSoundEvents.RAY_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.RAY_DEATH.get();
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
      this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 1.0, 20));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
   }

   public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
      boolean hurt = super.hurtServer(level, source, amount);
      if (hurt && !this.level().isClientSide() && source.getEntity() instanceof LivingEntity attacker && attacker != this) {
         this.setTarget(attacker);
      }

      return hurt;
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (!(target instanceof Player) || this.level().getDifficulty() != Difficulty.PEACEFUL) {
         super.setTarget(target);
      }
   }

   public boolean doHurtTarget(@NotNull ServerLevel level, @NotNull Entity target) {
      boolean result = super.doHurtTarget(level, target);
      if (result && !this.level().isClientSide() && target instanceof LivingEntity living) {
         living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), this);
      }

      return result;
   }

   public float getFinLag(float partialTick) {
      return Mth.lerp(partialTick, this.finLagO, this.finLag);
   }

   public float getTailLag(float partialTick) {
      return Mth.lerp(partialTick, this.tailLagO, this.tailLag);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
         this.swimTilt.tick(this);
         this.finLagO = this.finLag;
         this.tailLagO = this.tailLag;
         this.finLag = this.finLag + (this.swimTilt.swimPitch - this.finLag) * 0.15F;
         this.tailLag = this.tailLag + (this.swimTilt.swimPitch - this.tailLag) * 0.09F;
         this.animationSounds.tick(this);
      }
   }

   private void setupAnimationStates() {
      boolean inWater = this.isInWater();
      this.swimAnimationState.animateWhen(inWater, this.tickCount);
      this.idleAnimationState.animateWhen(!inWater, this.tickCount);
   }

   public boolean canUsePortal(boolean allowPassengers) {
      return false;
   }
}
