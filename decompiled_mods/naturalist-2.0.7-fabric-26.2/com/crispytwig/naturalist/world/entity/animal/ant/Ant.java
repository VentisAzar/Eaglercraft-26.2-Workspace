package com.crispytwig.naturalist.world.entity.animal.ant;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.world.entity.Catchable;
import com.crispytwig.naturalist.world.entity.PetTargeting;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.animal.TamableClimbingAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.level.block.AntHillBlock;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class Ant extends TamableClimbingAnimal implements NeutralMob, Catchable, DataDrivenVariantAnimal {
   private static final int PERSISTENT_ANGER_TIME = 500;
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Ant.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Long> DATA_ANGER_END_TIME = SynchedEntityData.defineId(Ant.class, EntityDataSerializers.LONG);
   private static final EntityDataAccessor<Boolean> FROM_HAND = SynchedEntityData.defineId(Ant.class, EntityDataSerializers.BOOLEAN);
   private int hillCooldown;
   @Nullable
   private EntityReference<LivingEntity> persistentAngerTarget;
   @Nullable
   private UUID carriedFoodId;
   @Nullable
   private CarriedFoodEntity carriedFood;
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();

   public Ant(EntityType<? extends TamableAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 6.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.FOLLOW_RANGE, 20.0);
   }

   @Override
   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
      builder.define(DATA_ANGER_END_TIME, -1L);
      builder.define(FROM_HAND, false);
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/ant.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   public void startHillCooldown() {
      this.hillCooldown = 400 + this.random.nextInt(800);
   }

   public long getPersistentAngerEndTime() {
      return (Long)this.entityData.get(DATA_ANGER_END_TIME);
   }

   public void setPersistentAngerEndTime(long endTime) {
      this.entityData.set(DATA_ANGER_END_TIME, endTime);
   }

   @Nullable
   public EntityReference<LivingEntity> getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
      this.persistentAngerTarget = target;
   }

   public void startPersistentAngerTimer() {
      this.setTimeToRemainAngry(500L);
   }

   @Nullable
   public UUID getOwnerUUID() {
      EntityReference<LivingEntity> owner = this.getOwnerReference();
      return owner == null ? null : owner.getUUID();
   }

   public void setOwnerUUID(@Nullable UUID owner) {
      this.setOwnerReference(owner == null ? null : EntityReference.of(owner));
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putInt("HillCooldown", this.hillCooldown);
      output.putBoolean("FromHand", this.fromHand());
      output.storeNullable("CarriedFood", UUIDUtil.CODEC, this.carriedFoodId);
      this.addPersistentAngerSaveData(output);
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.hillCooldown = input.getIntOr("HillCooldown", 0);
      this.setFromHand(input.getBooleanOr("FromHand", false));
      this.carriedFoodId = (UUID)input.read("CarriedFood", UUIDUtil.CODEC).orElse(null);
      this.readPersistentAngerSaveData(this.level(), input);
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

   @Override
   public void saveToHandTag(@NotNull ItemStack stack) {
      Catchable.saveDefaultDataToHandTag(this, stack);
      CompoundTag tag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      this.saveVariant(tag);
      UUID owner = this.getOwnerUUID();
      if (this.isTame() && owner != null) {
         tag.putBoolean("Tame", true);
         tag.store("Owner", UUIDUtil.CODEC, owner);
      }

      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }

   @Override
   public void loadFromHandTag(@NotNull CompoundTag tag) {
      Catchable.loadDefaultDataFromHandTag(this, tag);
      this.loadVariant(tag);
      Optional<UUID> owner = tag.read("Owner", UUIDUtil.CODEC);
      if (tag.getBooleanOr("Tame", false) && owner.isPresent()) {
         this.setOwnerUUID(owner.get());
         this.setTame(true, true);
      }
   }

   @Override
   public ItemStack getCaughtItemStack() {
      return new ItemStack((ItemLike)NaturalistRegistry.ANT.get());
   }

   @Nullable
   @Override
   public SoundEvent getPickupSound() {
      return null;
   }

   public boolean isFood(@NotNull ItemStack stack) {
      return false;
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob mob) {
      return null;
   }

   public @NonNull SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      this.selectVariantForSpawn(level);
      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
      this.goalSelector.addGoal(2, new Ant.AntStoreFoodGoal(this));
      this.goalSelector.addGoal(3, new Ant.AntGatherFoodGoal(this));
      this.goalSelector.addGoal(4, new Ant.AntEnterHillGoal(this, 1.0, 16, 5));
      this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F, 0.02F));
      this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(0, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(1, new OwnerHurtTargetGoal(this));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, new Class[0]).setAlertOthers(new Class[0]));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, this::isAngryAt));
      this.targetSelector.addGoal(4, new ResetUniversalAngerTargetGoal(this, true));
   }

   public void setTarget(@Nullable LivingEntity target) {
      if (target == null || !this.isOwnedBy(target)) {
         super.setTarget(target);
      }
   }

   public boolean wantsToAttack(@NotNull LivingEntity target, @NotNull LivingEntity owner) {
      return PetTargeting.wantsToAttack(target, owner);
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      Optional<InteractionResult> caught = Catchable.catchAnimal(player, hand, this, true);
      if (caught.isPresent()) {
         return caught.get();
      } else {
         ItemStack stack = player.getItemInHand(hand);
         if (stack.is(Items.SUGAR) && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
            this.playSound((SoundEvent)SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
         } else {
            return super.mobInteract(player, hand);
         }
      }
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide() && this.hillCooldown > 0) {
         this.hillCooldown--;
      }
   }

   public static boolean isFoodItem(@NotNull ItemStack stack) {
      return stack.has(DataComponents.FOOD);
   }

   public boolean isCarryingFood() {
      return this.getCarriedFood() != null;
   }

   @Nullable
   public CarriedFoodEntity getCarriedFood() {
      if (this.carriedFood != null && (this.carriedFood.isRemoved() || this.carriedFood.getItem().isEmpty())) {
         this.carriedFood = null;
      }

      if (this.carriedFood == null && this.carriedFoodId != null && this.level() instanceof ServerLevel server) {
         if (server.getEntity(this.carriedFoodId) instanceof CarriedFoodEntity item && item.isAlive() && !item.getItem().isEmpty()) {
            this.carriedFood = item;
         } else {
            this.carriedFoodId = null;
         }
      }

      return this.carriedFood;
   }

   public boolean isCarriedFood(@NotNull ItemEntity item) {
      return this.carriedFoodId != null && this.carriedFoodId.equals(item.getUUID());
   }

   public void onCarriedFoodTaken(@NotNull Player player) {
      this.detachCarriedFood();
      if (player.isAlive() && !this.isOwnedBy(player) && this.getTarget() == null) {
         this.setPersistentAngerTarget(EntityReference.of(player));
         this.startPersistentAngerTimer();
         this.setTarget(player);
      }
   }

   @Nullable
   private CarriedFoodEntity detachCarriedFood() {
      CarriedFoodEntity carried = this.getCarriedFood();
      this.carriedFood = null;
      this.carriedFoodId = null;
      return carried;
   }

   @Nullable
   private ItemEntity findNearbyFood() {
      List<ItemEntity> items = this.level()
         .getEntitiesOfClass(
            ItemEntity.class,
            this.getBoundingBox().inflate(8.0, 4.0, 8.0),
            e -> e.isAlive() && !e.hasPickUpDelay() && !(e instanceof CarriedFoodEntity) && isFoodItem(e.getItem())
         );
      return items.stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
   }

   private void pickUpOneFood(@NotNull ItemEntity source) {
      ItemStack stack = source.getItem();
      ItemStack one = stack.copyWithCount(1);
      if (stack.getCount() <= 1) {
         source.discard();
      } else {
         source.setItem(stack.copyWithCount(stack.getCount() - 1));
      }

      CarriedFoodEntity carried = new CarriedFoodEntity(this.level(), this, one);
      this.level().addFreshEntity(carried);
      this.carriedFood = carried;
      this.carriedFoodId = carried.getUUID();
      this.playSound(SoundEvents.ITEM_PICKUP, 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
   }

   public void consumeCarriedFood() {
      CarriedFoodEntity carried = this.detachCarriedFood();
      if (carried != null) {
         carried.discard();
      }
   }

   private void releaseCarriedFood() {
      CarriedFoodEntity carried = this.detachCarriedFood();
      if (carried != null) {
         carried.releaseToWorld();
      }
   }

   public void remove(@NotNull RemovalReason reason) {
      if (!this.level().isClientSide() && reason.shouldDestroy()) {
         this.releaseCarriedFood();
      }

      super.remove(reason);
   }

   protected void customServerAiStep(@NotNull ServerLevel level) {
      super.customServerAiStep(level);
      this.updatePersistentAnger(level, true);
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return NaturalistSoundEvents.ANT_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource source) {
      return NaturalistSoundEvents.ANT_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.ANT_DEATH.get();
   }

   protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
      this.playSound(NaturalistSoundEvents.ANT_STEP.get(), 0.375F, 1.0F);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   private void setupAnimationStates() {
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      this.walkAnimationState.animateWhen(moving, this.tickCount);
      this.idleAnimationState.animateWhen(!moving, this.tickCount);
   }

   public boolean canUsePortal(boolean allowPassengers) {
      return false;
   }

   private static class AntEnterHillGoal extends MoveToBlockGoal {
      private final Ant ant;

      public AntEnterHillGoal(Ant mob, double speedModifier, int searchRange, int verticalSearchRange) {
         super(mob, speedModifier, searchRange, verticalSearchRange);
         this.ant = mob;
      }

      public boolean canUse() {
         return this.ant.hillCooldown <= 0 && this.ant.getTarget() == null && !this.ant.isCarryingFood() && super.canUse();
      }

      public boolean canContinueToUse() {
         return this.ant.getTarget() == null && !this.ant.isCarryingFood() && super.canContinueToUse();
      }

      public void tick() {
         super.tick();
         if (this.isReachedTarget() && this.ant.level() instanceof ServerLevel level && !AntHillBlock.tryEnter(level, this.blockPos, this.ant)) {
            this.ant.startHillCooldown();
         }
      }

      protected boolean isValidTarget(@NotNull LevelReader level, @NotNull BlockPos pos) {
         return AntHillBlock.canAntEnter(level, pos, this.ant.getOwnerUUID());
      }
   }

   private static class AntGatherFoodGoal extends Goal {
      private final Ant ant;
      @Nullable
      private ItemEntity target;

      AntGatherFoodGoal(Ant ant) {
         this.ant = ant;
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         if (this.ant.tickCount % 10 == 0 && !this.ant.isCarryingFood() && this.ant.getTarget() == null) {
            this.target = this.ant.findNearbyFood();
            return this.target != null;
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return this.target != null && this.target.isAlive() && !this.target.hasPickUpDelay() && !this.ant.isCarryingFood() && this.ant.getTarget() == null;
      }

      public void start() {
         if (this.target != null) {
            this.ant.getNavigation().moveTo(this.target, 1.15);
         }
      }

      public void stop() {
         this.target = null;
         this.ant.getNavigation().stop();
      }

      public void tick() {
         if (this.target != null) {
            this.ant.getLookControl().setLookAt(this.target, 30.0F, 30.0F);
            if (this.ant.getNavigation().isDone()) {
               this.ant.getNavigation().moveTo(this.target, 1.15);
            }

            if (this.ant.distanceToSqr(this.target) < 1.0) {
               this.ant.pickUpOneFood(this.target);
            }
         }
      }
   }

   private static class AntStoreFoodGoal extends MoveToBlockGoal {
      private final Ant ant;

      AntStoreFoodGoal(Ant mob) {
         super(mob, 1.0, 16, 5);
         this.ant = mob;
      }

      public boolean canUse() {
         return this.ant.isCarryingFood() && this.ant.getTarget() == null && super.canUse();
      }

      public boolean canContinueToUse() {
         return this.ant.isCarryingFood() && this.ant.getTarget() == null && super.canContinueToUse();
      }

      public void tick() {
         super.tick();
         if (this.isReachedTarget() && this.ant.level() instanceof ServerLevel level) {
            AntHillBlock.storeFood(level, this.blockPos, this.ant);
         }
      }

      protected boolean isValidTarget(@NotNull LevelReader level, @NotNull BlockPos pos) {
         return AntHillBlock.canAntStore(level, pos, this.ant.getOwnerUUID());
      }
   }
}
