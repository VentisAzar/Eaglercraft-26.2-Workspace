package com.crispytwig.naturalist.world.entity.animal.deer;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistEntityTypeTags;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.ai.goal.BigPanicGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class Deer extends NaturalistAnimal implements DataDrivenVariantAnimal {
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Deer.class, EntityDataSerializers.STRING);
   private int panicTicks = 0;
   private int eatAnimationTick;
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState runAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState eatAnimationState = new SmoothAnimationState();

   public Deer(EntityType<? extends NaturalistAnimal> entityType, @NotNull Level level) {
      super(entityType, level);
   }

   public static @NotNull Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.2F).add(Attributes.STEP_HEIGHT, 2.0);
   }

   public boolean isEating() {
      return this.eatAnimationTick > 0;
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/deer/deer.png");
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

   public boolean isFood(ItemStack stack) {
      return stack.is(Items.APPLE);
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel serverLevel, @NotNull AgeableMob ageableMob) {
      Deer baby = (Deer)NaturalistEntityTypes.DEER.get().create(serverLevel, EntitySpawnReason.BREEDING);
      if (baby != null) {
         baby.setVariantString(this.getOffspringVariantId(ageableMob, this.random));
      }

      return baby;
   }

   public @NonNull SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      this.selectVariantForSpawn(level);
      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new BigPanicGoal(this, 1.6));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, Ingredient.of(Items.APPLE), true));
      this.goalSelector
         .addGoal(
            4,
            new AvoidEntityGoal(
               this, Player.class, 8.0F, 1.5, 2.0, livingEntity -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity) && !livingEntity.isDiscrete()
            )
         );
      this.goalSelector.addGoal(4, new AvoidEntityGoal(this, Monster.class, 4.0F, 1.5, 2.0));
      this.goalSelector
         .addGoal(4, new AvoidEntityGoal(this, Animal.class, 10.0F, 1.5, 2.0, livingEntity -> livingEntity.is(NaturalistEntityTypeTags.DEER_PREDATORS)));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.5));
      this.goalSelector.addGoal(6, new EatBlockGoal(this));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
   }

   public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
      boolean lastHurt = super.hurtServer(level, source, amount);
      if (lastHurt) {
         int ticks = 100 + this.random.nextInt(100);
         this.panicTicks = ticks;

         for (Deer deer : level.getEntitiesOfClass(Deer.class, this.getBoundingBox().inflate(8.0, 4.0, 8.0))) {
            deer.panicTicks = ticks;
         }
      }

      return lastHurt;
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      } else {
         if (this.panicTicks >= 0) {
            this.panicTicks--;
         }

         if (this.panicTicks == 0 && this.getLastHurtByMob() != null) {
            this.setLastHurtByMob(null);
         }
      }
   }

   private void setupAnimationStates() {
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      this.eatAnimationState.animateWhen(this.isEating(), this.tickCount);
      this.walkAnimationState.animateWhen(moving && !this.isSprinting(), this.tickCount);
      this.runAnimationState.animateWhen(moving && this.isSprinting(), this.tickCount);
      this.idleAnimationState.animateWhen(!moving, this.tickCount);
   }

   public void aiStep() {
      if (this.level().isClientSide()) {
         this.eatAnimationTick = Math.max(0, this.eatAnimationTick - 1);
      }

      super.aiStep();
   }

   public void customServerAiStep(@NotNull ServerLevel level) {
      super.customServerAiStep(level);
      this.setSprinting(this.getMoveControl().hasWanted() && this.getMoveControl().getSpeedModifier() >= 1.5);
   }

   public void handleEntityEvent(byte id) {
      if (id == 10) {
         this.eatAnimationTick = 40;
      } else {
         super.handleEntityEvent(id);
      }
   }

   public void ate() {
      if (this.isBaby()) {
         this.ageUp(60);
      }
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return this.isBaby() ? NaturalistSoundEvents.DEER_AMBIENT_BABY.get() : NaturalistSoundEvents.DEER_AMBIENT.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return this.isBaby() ? NaturalistSoundEvents.DEER_HURT_BABY.get() : NaturalistSoundEvents.DEER_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return this.isBaby() ? NaturalistSoundEvents.DEER_DEATH_BABY.get() : NaturalistSoundEvents.DEER_DEATH.get();
   }

   public float getVoicePitch() {
      return NaturalistAnimal.defaultVoicePitch(this.random);
   }
}
