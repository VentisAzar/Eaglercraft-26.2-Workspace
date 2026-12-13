package com.crispytwig.naturalist.world.entity.animal.lion;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistEntityTypeTags;
import com.crispytwig.naturalist.tags.NaturalistItemTags;
import com.crispytwig.naturalist.world.entity.AnimationTimer;
import com.crispytwig.naturalist.world.entity.FollowingPet;
import com.crispytwig.naturalist.world.entity.HuntingAnimal;
import com.crispytwig.naturalist.world.entity.NocturnalHostile;
import com.crispytwig.naturalist.world.entity.PetTargeting;
import com.crispytwig.naturalist.world.entity.SleepingAnimal;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.ai.goal.BabyHurtByTargetGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.BabyPanicGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.PetFollowOwnerGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.SleepGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.AgeableMob.AgeableMobGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Lion extends TamableAnimal implements SleepingAnimal, FollowingPet, HuntingAnimal, NocturnalHostile, DataDrivenVariantAnimal {
   private static final Predicate<ItemStack> FOOD_ITEMS = stack -> stack.is(NaturalistItemTags.LION_FOOD_ITEMS);
   private static final Identifier BABY_SPEED_BOOST_ID = Naturalist.location("baby_speed_boost");
   private static final AttributeModifier BABY_SPEED_BOOST = new AttributeModifier(BABY_SPEED_BOOST_ID, 0.05, Operation.ADD_VALUE);
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Lion.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(Lion.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HAS_MANE = SynchedEntityData.defineId(Lion.class, EntityDataSerializers.BOOLEAN);
   private boolean followingOwner = true;
   private int huntingCooldown;
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState runAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState preyAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState sleepAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState sleep2AnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState sitAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState attackAnimationState = SmoothAnimationState.instant();
   private final AnimationTimer attackAnimTimer = new AnimationTimer(5);

   public Lion(@NotNull EntityType<? extends TamableAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 30.0)
         .add(Attributes.MOVEMENT_SPEED, 0.25)
         .add(Attributes.ATTACK_DAMAGE, 7.0)
         .add(Attributes.FOLLOW_RANGE, 32.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
      builder.define(SLEEPING, false);
      builder.define(HAS_MANE, false);
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/lion/lion.png");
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
   public boolean isFollowingOwner() {
      return this.followingOwner;
   }

   @Override
   public void setFollowingOwner(boolean following) {
      this.followingOwner = following;
   }

   @Override
   public int getHuntingCooldown() {
      return this.huntingCooldown;
   }

   @Override
   public void setHuntingCooldown(int ticks) {
      this.huntingCooldown = ticks;
   }

   @Override
   public void setSleeping(boolean sleeping) {
      this.entityData.set(SLEEPING, sleeping);
   }

   public boolean isSleeping() {
      return (Boolean)this.entityData.get(SLEEPING);
   }

   public void setHasMane(boolean hasMane) {
      this.entityData.set(HAS_MANE, hasMane);
   }

   public boolean hasMane() {
      return (Boolean)this.entityData.get(HAS_MANE);
   }

   public boolean usesAltSleepPose() {
      return (this.getUUID().hashCode() & 1) == 0;
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putBoolean("Mane", this.hasMane());
      FollowingPet.savePet(this, output);
      this.saveHuntingCooldown(output);
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.setHasMane(input.getBooleanOr("Mane", false));
      FollowingPet.loadPet(this, input);
      this.loadHuntingCooldown(input);
   }

   @NotNull
   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData
   ) {
      this.selectVariantForSpawn(level);
      super.finalizeSpawn(level, difficulty, reason, spawnData);
      boolean prideSpawn = reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION;
      boolean prideLeader = spawnData == null;
      if (prideLeader) {
         spawnData = new AgeableMobGroupData(true);
      }

      this.setHasMane((!prideSpawn || !prideLeader) && this.getRandom().nextBoolean());
      AgeableMobGroupData ageableMobGroupData;
      if ((ageableMobGroupData = (AgeableMobGroupData)spawnData).getGroupSize() > 2 && this.getRandom().nextFloat() < 0.7F) {
         this.setAge(-24000);
      }

      ageableMobGroupData.increaseGroupSizeByOne();
      RandomSource random = level.getRandom();
      Objects.requireNonNull(this.getAttribute(Attributes.FOLLOW_RANGE))
         .addPermanentModifier(
            new AttributeModifier(Naturalist.location("random_spawn_bonus"), random.triangle(0.0, 0.11485000000000001), Operation.ADD_MULTIPLIED_BASE)
         );
      return spawnData;
   }

   public boolean isFood(@NotNull ItemStack stack) {
      return FOOD_ITEMS.test(stack);
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel serverLevel, @NotNull AgeableMob ageableMob) {
      Lion baby = (Lion)NaturalistEntityTypes.LION.get().create(serverLevel, EntitySpawnReason.BREEDING);
      if (baby != null) {
         baby.setVariantString(this.getOffspringVariantId(ageableMob, this.random));
      }

      return baby;
   }

   protected void ageBoundaryReached() {
      super.ageBoundaryReached();
      this.setHasMane(this.getRandom().nextBoolean());
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.6, true));
      this.goalSelector.addGoal(2, new BabyPanicGoal(this, 1.25));
      this.goalSelector.addGoal(3, new SleepGoal(this));
      this.goalSelector.addGoal(4, new TemptGoal(this, 1.0, FOOD_ITEMS, false));
      this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(4, new Lion.LionFollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(5, new PetFollowOwnerGoal(this, 1.3, 7.0F, 2.0F));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
      this.goalSelector.addGoal(6, new Lion.LionFollowLeaderGoal(this, 1.1, 8.0F, 24.0F));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new BabyHurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new OwnerHurtTargetGoal(this));
      this.targetSelector
         .addGoal(
            4,
            new NearestAttackableTargetGoal(
               this,
               LivingEntity.class,
               10,
               true,
               true,
               (entity, level) -> entity.is(NaturalistEntityTypeTags.LION_HOSTILES)
                  && !entity.isBaby()
                  && !this.isSleeping()
                  && !this.isBaby()
                  && this.isNightTime()
                  && this.canHunt()
            )
         );
   }

   public boolean wantsToAttack(@NotNull LivingEntity target, @NotNull LivingEntity owner) {
      return PetTargeting.wantsToAttack(target, owner);
   }

   public boolean isSteppingCarefully() {
      return this.isCrouching() || super.isSteppingCarefully();
   }

   public boolean canAttack(@NotNull LivingEntity target) {
      return PetTargeting.protectsOwnedPet(this, target) && super.canAttack(target);
   }

   public boolean killedEntity(@NotNull ServerLevel level, @NotNull LivingEntity killed, @NotNull DamageSource source) {
      boolean result = super.killedEntity(level, killed, source);
      if (result) {
         this.startHuntingCooldown();
      }

      return result;
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      InteractionResult whistle = FollowingPet.tryWhistle(this, player, hand);
      if (whistle != null) {
         return whistle;
      }

      if (this.isTame() && this.isBaby() && this.isFood(stack)) {
         this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         return InteractionResult.SUCCESS;
      } else {
         if (this.level().isClientSide()) {
            boolean canInteract = this.isOwnedBy(player) || this.isTame() || this.isBaby() && this.isFood(stack) && !this.isTame();
            return (InteractionResult)(canInteract ? InteractionResult.CONSUME : InteractionResult.PASS);
         }

         if (this.isTame()) {
            if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               this.heal(
                  stack.has(DataComponents.FOOD) ? ((FoodProperties)Objects.requireNonNull((FoodProperties)stack.get(DataComponents.FOOD))).nutrition() : 4.0F
               );
               return InteractionResult.SUCCESS;
            } else {
               InteractionResult interactionResult = super.mobInteract(player, hand);
               if ((!interactionResult.consumesAction() || this.isBaby()) && this.isOwnedBy(player)) {
                  this.setOrderedToSit(!this.isOrderedToSit());
                  this.jumping = false;
                  this.navigation.stop();
                  this.setTarget(null);
                  return InteractionResult.SUCCESS;
               } else {
                  return interactionResult;
               }
            }
         } else if (this.isBaby() && this.isFood(stack)) {
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            if (this.random.nextInt(3) == 0) {
               this.tame(player);
               this.navigation.stop();
               this.setTarget(null);
               this.setOrderedToSit(true);
               this.level().broadcastEntityEvent(this, (byte)7);
            } else {
               this.level().broadcastEntityEvent(this, (byte)6);
            }

            return InteractionResult.SUCCESS;
         } else {
            return super.mobInteract(player, hand);
         }
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.isSleeping() || this.isImmobile()) {
         this.jumping = false;
         this.xxa = 0.0F;
         this.zza = 0.0F;
      }
   }

   public void customServerAiStep(@NotNull ServerLevel level) {
      this.tickHuntingCooldown();
      this.updateBabySpeed();
      if (this.getMoveControl().hasWanted()) {
         double speedModifier = this.getMoveControl().getSpeedModifier();
         if (speedModifier >= 1.05 && this.onGround()) {
            this.setPose(Pose.STANDING);
            this.setSprinting(true);
         } else {
            this.setPose(Pose.STANDING);
            this.setSprinting(false);
         }
      } else {
         this.setPose(Pose.STANDING);
         this.setSprinting(false);
      }
   }

   private void updateBabySpeed() {
      AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) {
         boolean hasBoost = speed.hasModifier(BABY_SPEED_BOOST_ID);
         if (this.isBaby()) {
            if (!hasBoost) {
               speed.addTransientModifier(BABY_SPEED_BOOST);
            }
         } else if (hasBoost) {
            speed.removeModifier(BABY_SPEED_BOOST_ID);
         }
      }
   }

   @Override
   public boolean canSleep() {
      long dayTime = this.level().getDefaultClockTime();
      return !this.isTame() && this.getTarget() == null && !this.level().isWaterAt(this.blockPosition()) ? dayTime > 6000L && dayTime < 13000L : false;
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return this.isBaby() ? NaturalistSoundEvents.LION_AMBIENT_BABY.get() : NaturalistSoundEvents.LION_AMBIENT.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return this.isBaby() ? NaturalistSoundEvents.LION_HURT_BABY.get() : NaturalistSoundEvents.LION_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return this.isBaby() ? NaturalistSoundEvents.LION_DEATH_BABY.get() : NaturalistSoundEvents.LION_DEATH.get();
   }

   public float getVoicePitch() {
      return NaturalistAnimal.defaultVoicePitch(this.random);
   }

   public int getAmbientSoundInterval() {
      return 900;
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   private void setupAnimationStates() {
      boolean baby = this.isBaby();
      boolean sitting = baby && this.isInSittingPose();
      boolean sleeping = this.isSleeping() || !baby && this.isInSittingPose();
      boolean altSleep = !baby && this.usesAltSleepPose();
      boolean posing = sitting || sleeping;
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      this.sitAnimationState.animateWhen(sitting, this.tickCount);
      this.sleepAnimationState.animateWhen(sleeping && !altSleep, this.tickCount);
      this.sleep2AnimationState.animateWhen(sleeping && altSleep, this.tickCount);
      this.attackAnimationState.animateWhen(this.attackAnimTimer.tick(this.swinging), this.tickCount);
      this.runAnimationState.animateWhen(!posing && moving && this.isSprinting(), this.tickCount);
      this.preyAnimationState.animateWhen(!posing && moving && !this.isSprinting() && this.isCrouching(), this.tickCount);
      this.walkAnimationState.animateWhen(!posing && moving && !this.isSprinting() && !this.isCrouching(), this.tickCount);
      this.idleAnimationState.animateWhen(!posing && !moving, this.tickCount);
   }

   static class LionFollowLeaderGoal extends Goal {
      private final Lion mob;
      @Nullable
      private Lion followingMob;
      private final double speedModifier;
      private final PathNavigation navigation;
      private int timeToRecalcPath;
      private final float stopDistance;
      private float oldWaterCost;
      private final float areaSize;

      public LionFollowLeaderGoal(Lion mob, double speedModifier, float stopDistance, float areaSize) {
         this.mob = mob;
         this.speedModifier = speedModifier;
         this.navigation = mob.getNavigation();
         this.stopDistance = stopDistance;
         this.areaSize = areaSize;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (this.mob.isBaby()) {
            return false;
         }

         List<Lion> nearbyLions = this.mob
            .level()
            .getEntitiesOfClass(
               Lion.class, this.mob.getBoundingBox().inflate(this.areaSize), lionx -> lionx != this.mob && !lionx.isBaby() && !lionx.isInvisible()
            );
         Lion leader = null;

         for (Lion lion : nearbyLions) {
            if (!lion.hasMane() && (leader == null || lion.getUUID().compareTo(leader.getUUID()) < 0)) {
               leader = lion;
            }
         }

         if (leader == null) {
            return false;
         }

         if (!this.mob.hasMane() && this.mob.getUUID().compareTo(leader.getUUID()) < 0) {
            return false;
         }

         this.followingMob = leader;
         return true;
      }

      public boolean canContinueToUse() {
         return this.followingMob != null && !this.navigation.isDone() && this.mob.distanceToSqr(this.followingMob) > this.stopDistance * this.stopDistance;
      }

      public void start() {
         this.timeToRecalcPath = 0;
         this.oldWaterCost = this.mob.getPathfindingMalus(PathType.WATER);
         this.mob.setPathfindingMalus(PathType.WATER, 0.0F);
      }

      public void stop() {
         this.followingMob = null;
         this.navigation.stop();
         this.mob.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
      }

      public void tick() {
         if (this.followingMob != null && !this.mob.isLeashed()) {
            this.mob.getLookControl().setLookAt(this.followingMob, 10.0F, this.mob.getMaxHeadXRot());
            if (--this.timeToRecalcPath <= 0) {
               this.timeToRecalcPath = this.adjustedTickDelay(10);
               double d = this.mob.getX() - this.followingMob.getX();
               double f;
               double e;
               double g = d * d + (e = this.mob.getY() - this.followingMob.getY()) * e + (f = this.mob.getZ() - this.followingMob.getZ()) * f;
               if (!(g <= this.stopDistance * this.stopDistance)) {
                  this.navigation.moveTo(this.followingMob, this.speedModifier);
               } else {
                  this.navigation.stop();
                  LookControl lookControl = this.followingMob.getLookControl();
                  if (g <= this.stopDistance
                     || lookControl.getWantedX() == this.mob.getX()
                        && lookControl.getWantedY() == this.mob.getY()
                        && lookControl.getWantedZ() == this.mob.getZ()) {
                     double h = this.followingMob.getX() - this.mob.getX();
                     double i = this.followingMob.getZ() - this.mob.getZ();
                     this.navigation.moveTo(this.mob.getX() - h, this.mob.getY(), this.mob.getZ() - i, this.speedModifier);
                  }
               }
            }
         }
      }
   }

   static class LionFollowParentGoal extends FollowParentGoal {
      private final Lion lion;

      public LionFollowParentGoal(Lion animal, double speedModifier) {
         super(animal, speedModifier);
         this.lion = animal;
      }

      public boolean canUse() {
         return !this.lion.isSleeping() && !this.lion.isTame() && super.canUse();
      }

      public boolean canContinueToUse() {
         return !this.lion.isSleeping() && !this.lion.isTame() && super.canContinueToUse();
      }
   }
}
