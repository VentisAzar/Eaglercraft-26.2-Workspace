package com.crispytwig.naturalist.world.entity.animal.rat;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistMobVariants;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistItemTags;
import com.crispytwig.naturalist.world.entity.AnimationSoundPlayer;
import com.crispytwig.naturalist.world.entity.AnimationSoundTrack;
import com.crispytwig.naturalist.world.entity.Catchable;
import com.crispytwig.naturalist.world.entity.ContainerBoundWorker;
import com.crispytwig.naturalist.world.entity.FollowingPet;
import com.crispytwig.naturalist.world.entity.SleepingAnimal;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.ai.goal.PetFollowOwnerGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.RatHarvestCropsGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.SleepGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.animal.TamableClimbingAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.entity.variant.MobVariant;
import java.util.EnumSet;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Containers;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.AgeableMob.AgeableMobGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class Rat extends TamableClimbingAnimal implements SleepingAnimal, FollowingPet, Catchable, DataDrivenVariantAnimal, ContainerBoundWorker {
   public static final String[] VARIANT_NAMES = new String[]{"black", "brown", "white"};
   private static final int WORK_RADIUS = 7;
   private static final int CARRY_SLOTS = 27;
   @Nullable
   private BlockPos workstationPos;
   private final SimpleContainer carriedItems = new SimpleContainer(27);
   private static final Predicate<ItemStack> FOOD_ITEMS = stack -> stack.is(NaturalistItemTags.RAT_FOOD);
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Rat.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> SLEEPING = SynchedEntityData.defineId(Rat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> INTERESTED = SynchedEntityData.defineId(Rat.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FROM_HAND = SynchedEntityData.defineId(Rat.class, EntityDataSerializers.BOOLEAN);
   private boolean followingOwner = true;
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState runAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState swimAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState standingAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState sleepAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState sitAnimationState = SmoothAnimationState.pose();
   private static final AnimationSoundTrack WALK_SOUNDS = AnimationSoundTrack.builder(0.5F, true)
      .at(0.06F, NaturalistSoundEvents.RAT_STEP, 0.25F, 1.0F)
      .at(0.19F, NaturalistSoundEvents.RAT_STEP, 0.15F, 1.0F)
      .at(0.31F, NaturalistSoundEvents.RAT_STEP, 0.25F, 1.0F)
      .at(0.44F, NaturalistSoundEvents.RAT_STEP, 0.15F, 1.0F)
      .build();
   private static final AnimationSoundTrack RUN_SOUNDS = AnimationSoundTrack.builder(0.625F, true)
      .at(0.42F, NaturalistSoundEvents.RAT_STEP, 0.25F, 1.0F)
      .at(0.58F, NaturalistSoundEvents.RAT_STEP, 0.15F, 1.0F)
      .build();
   private final AnimationSoundPlayer animationSounds = new AnimationSoundPlayer()
      .add(this.walkAnimationState, WALK_SOUNDS)
      .add(this.runAnimationState, RUN_SOUNDS);

   public Rat(EntityType<? extends TamableAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.2);
   }

   @Override
   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, NaturalistMobVariants.RAT_BLACK.identifier().toString());
      builder.define(SLEEPING, false);
      builder.define(INTERESTED, false);
      builder.define(FROM_HAND, false);
   }

   @Override
   public ResourceKey<MobVariant> getDefaultVariant() {
      return NaturalistMobVariants.RAT_BLACK;
   }

   @Override
   public String[] getLegacyVariantNames() {
      return VARIANT_NAMES;
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/rat/black.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   public boolean isSleeping() {
      return (Boolean)this.entityData.get(SLEEPING);
   }

   @Override
   public void setSleeping(boolean sleeping) {
      this.entityData.set(SLEEPING, sleeping);
   }

   public boolean isInterested() {
      return (Boolean)this.entityData.get(INTERESTED);
   }

   public void setInterested(boolean interested) {
      this.entityData.set(INTERESTED, interested);
   }

   @Override
   public boolean isFollowingOwner() {
      return this.followingOwner;
   }

   @Override
   public void setFollowingOwner(boolean following) {
      this.followingOwner = following;
   }

   @Nullable
   public BlockPos getWorkstationPos() {
      return this.workstationPos;
   }

   public void setWorkstation(@Nullable BlockPos pos) {
      this.workstationPos = pos == null ? null : pos.immutable();
      if (this.workstationPos != null) {
         this.setHomeTo(this.workstationPos, 7);
      } else {
         this.clearHome();
      }
   }

   @Override
   public void tryAssignWorkstation(BlockPos pos) {
      if (this.isTame() && ContainerBoundWorker.getContainer(this.level(), pos) != null) {
         this.setWorkstation(pos);
         this.setFollowingOwner(false);
         this.setOrderedToSit(false);
      }
   }

   public SimpleContainer getCarriedItems() {
      return this.carriedItems;
   }

   public boolean isCarryFull() {
      for (int i = 0; i < this.carriedItems.getContainerSize(); i++) {
         if (this.carriedItems.getItem(i).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void dropCarriedItems() {
      Containers.dropContents(this.level(), this.blockPosition(), this.carriedItems);
   }

   public void die(@NotNull DamageSource cause) {
      if (!this.level().isClientSide()) {
         this.dropCarriedItems();
      }

      super.die(cause);
   }

   @Override
   public boolean fromHand() {
      return (Boolean)this.entityData.get(FROM_HAND);
   }

   @Override
   public void setFromHand(boolean fromHand) {
      this.entityData.set(FROM_HAND, fromHand);
   }

   public boolean requiresCustomPersistence() {
      return super.requiresCustomPersistence() || this.fromHand();
   }

   protected void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putBoolean("FromHand", this.fromHand());
      if (this.workstationPos != null) {
         output.putLong("Workstation", this.workstationPos.asLong());
      }

      this.carriedItems.storeAsItemList(output.list("CarriedItems", ItemStack.CODEC));
      FollowingPet.savePet(this, output);
   }

   protected void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.setFromHand(input.getBooleanOr("FromHand", false));
      this.setWorkstation(input.getLong("Workstation").<BlockPos>map(BlockPos::of).orElse(null));
      input.list("CarriedItems", ItemStack.CODEC).ifPresent(this.carriedItems::fromItemList);
      FollowingPet.loadPet(this, input);
   }

   @Override
   public void saveToHandTag(@NotNull ItemStack stack) {
      Catchable.saveDefaultDataToHandTag(this, stack);
      CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      this.saveVariant(tag);
      tag.putInt("Age", this.getAge());
      Catchable.saveTamableDataToHandTag(this, tag);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   @Override
   public void loadFromHandTag(@NotNull CompoundTag tag) {
      Catchable.loadDefaultDataFromHandTag(this, tag);
      this.loadVariant(tag);
      this.setAge(tag.getIntOr("Age", 0));
      Catchable.loadTamableDataFromHandTag(this, tag);
   }

   @Override
   public ItemStack getCaughtItemStack() {
      return new ItemStack((ItemLike)NaturalistRegistry.RAT.get());
   }

   @Nullable
   @Override
   public SoundEvent getPickupSound() {
      return null;
   }

   public boolean isFood(@NotNull ItemStack stack) {
      return FOOD_ITEMS.test(stack);
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob mob) {
      Rat baby = (Rat)NaturalistEntityTypes.RAT.get().create(level, EntitySpawnReason.BREEDING);
      if (baby != null) {
         baby.setVariantString(this.getOffspringVariantId(mob, this.random));
         if (this.isTame()) {
            baby.setOwnerReference(this.getOwnerReference());
            baby.setTame(true, true);
         }
      }

      return baby;
   }

   public @NonNull SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      if (spawnType != EntitySpawnReason.BUCKET) {
         this.selectVariantForSpawn(level);
      }

      if (spawnGroupData == null) {
         spawnGroupData = new AgeableMobGroupData(0.05F);
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(3, new SleepGoal(this));
      this.goalSelector.addGoal(4, new Rat.RatBegGoal(this));
      this.goalSelector.addGoal(5, new TemptGoal(this, 1.25, FOOD_ITEMS, false));
      this.goalSelector.addGoal(6, new RatHarvestCropsGoal(this, 1.2, 7));
      this.goalSelector.addGoal(6, new FollowParentGoal(this, 1.1));
      this.goalSelector.addGoal(7, new PetFollowOwnerGoal(this, 1.4, 10.0F, 3.0F) {
         public void start() {
            super.start();
            Rat.this.setSprinting(true);
         }

         public void stop() {
            super.stop();
            Rat.this.setSprinting(false);
         }
      });
      this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 6.0F, 0.02F));
      this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
   }

   @Override
   public boolean canSleep() {
      return !this.level().isBrightOutside()
            && !this.level().isThundering()
            && !this.isInWater()
            && !this.isOnFire()
            && this.onGround()
            && !this.isOrderedToSit()
            && !this.isPassenger()
         ? this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(12.0, 6.0, 12.0), mob -> !(mob instanceof Rat)).isEmpty()
         : false;
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      InteractionResult whistle = FollowingPet.tryWhistle(this, player, hand);
      if (whistle != null) {
         return whistle;
      }

      if (this.isTame()) {
         Optional<InteractionResult> caught = Catchable.catchAnimal(player, hand, this, true);
         if (caught.isPresent()) {
            return caught.get();
         }
      }

      ItemStack stack = player.getItemInHand(hand);
      if (this.isFood(stack)) {
         if (!this.isTame()) {
            if (!player.getAbilities().instabuild) {
               stack.shrink(1);
            }

            if (!this.level().isClientSide()) {
               if (this.random.nextInt(10) < 7) {
                  this.tame(player);
                  this.setOrderedToSit(true);
                  this.navigation.stop();
                  this.level().broadcastEntityEvent(this, (byte)7);
               } else {
                  this.level().broadcastEntityEvent(this, (byte)6);
               }
            }

            return InteractionResult.SUCCESS;
         } else if (this.getHealth() < this.getMaxHealth()) {
            if (!this.level().isClientSide()) {
               this.usePlayerItem(player, hand, stack);
               this.heal(2.0F);
               this.playSound(NaturalistAnimal.eatingSound(stack), 1.0F, 1.0F);
            }

            return InteractionResult.SUCCESS;
         } else {
            return super.mobInteract(player, hand);
         }
      } else if (this.isTame() && this.isOwnedBy(player) && !player.isSecondaryUseActive()) {
         this.setOrderedToSit(!this.isOrderedToSit());
         this.jumping = false;
         this.navigation.stop();
         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return this.isSleeping() ? null : NaturalistSoundEvents.RAT_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource source) {
      return NaturalistSoundEvents.RAT_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.RAT_DEATH.get();
   }

   @NotNull
   protected SoundEvent getSwimSound() {
      return NaturalistSoundEvents.RAT_SWIM.get();
   }

   protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
         this.animationSounds.tick(this);
      }
   }

   private void setupAnimationStates() {
      boolean sitting = this.isInSittingPose();
      boolean sleeping = !sitting && this.isSleeping();
      boolean swimming = !sitting && !sleeping && this.isInWater();
      boolean posing = sitting || sleeping || swimming;
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      boolean running = moving && (this.isSprinting() || this.getDeltaMovement().horizontalDistanceSqr() > 0.01);
      this.sitAnimationState.animateWhen(sitting, this.tickCount);
      this.sleepAnimationState.animateWhen(sleeping, this.tickCount);
      this.swimAnimationState.animateWhen(swimming, this.tickCount);
      this.walkAnimationState.animateWhen(!posing && moving && !running, this.tickCount);
      this.runAnimationState.animateWhen(!posing && running, this.tickCount);
      this.standingAnimationState.animateWhen(!posing && !moving && this.isInterested(), this.tickCount);
      this.idleAnimationState.animateWhen(!posing && !moving && !this.isInterested(), this.tickCount);
   }

   protected void doPush(@NotNull Entity entity) {
   }

   public boolean canUsePortal(boolean allowPassengers) {
      return false;
   }

   private static class RatBegGoal extends Goal {
      private final Rat rat;
      private final TargetingConditions begTargeting;
      @Nullable
      private Player player;
      private int lookTime;

      public RatBegGoal(Rat rat) {
         this.rat = rat;
         this.begTargeting = TargetingConditions.forNonCombat().range(4.0);
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         this.player = getServerLevel(this.rat).getNearestPlayer(this.begTargeting, this.rat);
         return this.player != null && this.playerHoldingFood(this.player);
      }

      public boolean canContinueToUse() {
         return this.player != null
            && this.player.isAlive()
            && this.lookTime > 0
            && this.rat.distanceToSqr(this.player) <= 25.0
            && this.playerHoldingFood(this.player);
      }

      public void start() {
         this.rat.setInterested(true);
         this.rat.getNavigation().stop();
         this.lookTime = this.adjustedTickDelay(40 + this.rat.getRandom().nextInt(40));
      }

      public void stop() {
         this.rat.setInterested(false);
         this.player = null;
      }

      public void tick() {
         if (this.player != null) {
            this.rat.getLookControl().setLookAt(this.player.getX(), this.player.getEyeY(), this.player.getZ(), 10.0F, this.rat.getMaxHeadXRot());
         }

         this.lookTime--;
      }

      private boolean playerHoldingFood(Player player) {
         for (InteractionHand hand : InteractionHand.values()) {
            if (this.rat.isFood(player.getItemInHand(hand))) {
               return true;
            }
         }

         return false;
      }
   }
}
