package com.crispytwig.naturalist.world.entity.animal.tortoise;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistMobVariants;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistBlockTags;
import com.crispytwig.naturalist.tags.NaturalistItemTags;
import com.crispytwig.naturalist.world.entity.EggLayingAnimal;
import com.crispytwig.naturalist.world.entity.FollowingPet;
import com.crispytwig.naturalist.world.entity.HidingAnimal;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.ai.goal.EggLayingBreedGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.HideGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.LayEggGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.PetFollowOwnerGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.entity.variant.MobVariant;
import com.crispytwig.naturalist.world.level.block.TortoiseEggBlock;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Tortoise extends TamableAnimal implements HidingAnimal, EggLayingAnimal, FollowingPet, DataDrivenVariantAnimal {
   public static final String[] VARIANT_NAMES = new String[]{"brown", "green", "black"};
   private static final Predicate<ItemStack> TEMPT_ITEMS = stack -> stack.is(NaturalistItemTags.TORTOISE_TEMPT_ITEMS);
   private static final EntityDataAccessor<String> VARIANT_ID = SynchedEntityData.defineId(Tortoise.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> HAS_EGG = SynchedEntityData.defineId(Tortoise.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> LAYING_EGG = SynchedEntityData.defineId(Tortoise.class, EntityDataSerializers.BOOLEAN);
   private boolean followingOwner = true;
   int layEggCounter;
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState sitAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState digAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState hideAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState hurtAnimationState = SmoothAnimationState.instant();

   public Tortoise(@NotNull EntityType<? extends TamableAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static @NotNull Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MOVEMENT_SPEED, 0.17F)
         .add(Attributes.MAX_HEALTH, 30.0)
         .add(Attributes.ATTACK_DAMAGE, 2.0)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(VARIANT_ID, NaturalistMobVariants.TORTOISE_BROWN.identifier().toString());
      builder.define(HAS_EGG, false);
      builder.define(LAYING_EGG, false);
   }

   @Override
   public ResourceKey<MobVariant> getDefaultVariant() {
      return NaturalistMobVariants.TORTOISE_BROWN;
   }

   @Override
   public String[] getLegacyVariantNames() {
      return VARIANT_NAMES;
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/tortoise/brown.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(VARIANT_ID);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(VARIANT_ID, location);
   }

   @Override
   public boolean hasEgg() {
      return (Boolean)this.entityData.get(HAS_EGG);
   }

   @Override
   public void setHasEgg(boolean hasEgg) {
      this.entityData.set(HAS_EGG, hasEgg);
   }

   @Override
   public boolean isLayingEgg() {
      return (Boolean)this.entityData.get(LAYING_EGG);
   }

   @Override
   public void setLayingEgg(boolean isLayingEgg) {
      this.entityData.set(LAYING_EGG, isLayingEgg);
   }

   @Override
   public int getLayEggCounter() {
      return this.layEggCounter;
   }

   @Override
   public void setLayEggCounter(int layEggCounter) {
      this.layEggCounter = layEggCounter;
   }

   @Override
   public Block getEggBlock() {
      return (Block)NaturalistRegistry.TORTOISE_EGG.get();
   }

   @Override
   public BlockState createEggBlockState(int eggCount) {
      return (BlockState)((BlockState)this.getEggBlock().defaultBlockState().setValue(TurtleEggBlock.EGGS, eggCount))
         .setValue(TortoiseEggBlock.VARIANT, this.getLegacyVariantIndex());
   }

   @Override
   public TagKey<Block> getEggLayableBlockTag() {
      return NaturalistBlockTags.TORTOISE_EGG_LAYABLE_ON;
   }

   @Override
   public boolean isFollowingOwner() {
      return this.followingOwner;
   }

   @Override
   public void setFollowingOwner(boolean following) {
      this.followingOwner = following;
   }

   protected void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putBoolean("HasEgg", this.hasEgg());
      FollowingPet.savePet(this, output);
   }

   protected void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.setHasEgg(input.getBooleanOr("HasEgg", false));
      FollowingPet.loadPet(this, input);
   }

   @NotNull
   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData
   ) {
      this.selectVariantForSpawn(level);
      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public boolean isFood(@NotNull ItemStack stack) {
      return TEMPT_ITEMS.test(stack);
   }

   public boolean canMate(@NotNull Animal otherAnimal) {
      if (!this.isTame()) {
         return false;
      } else {
         return !(otherAnimal instanceof Tortoise tortoise) ? false : tortoise.isTame() && super.canMate(otherAnimal);
      }
   }

   public boolean canFallInLove() {
      return super.canFallInLove() && !this.hasEgg();
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel serverLevel, @NotNull AgeableMob ageableMob) {
      Tortoise tortoise = (Tortoise)NaturalistEntityTypes.TORTOISE.get().create(serverLevel, EntitySpawnReason.BREEDING);
      if (ageableMob instanceof Tortoise tortoiseParent) {
         assert tortoise != null;
         tortoise.setVariantString(this.getOffspringVariantId(tortoiseParent, this.random));
         tortoise.setOwnerReference(this.random.nextBoolean() ? tortoiseParent.getOwnerReference() : this.getOwnerReference());
      }

      return tortoise;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new EggLayingBreedGoal(this, 1.0));
      this.goalSelector.addGoal(1, new LayEggGoal(this, 1.0));
      this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(1, new HideGoal(this));
      this.goalSelector.addGoal(2, new TemptGoal(this, 1.0, TEMPT_ITEMS, false));
      this.goalSelector.addGoal(3, new PetFollowOwnerGoal(this, 1.0, 10.0F, 5.0F));
      this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
   }

   protected float getWaterSlowDown() {
      return 0.96F;
   }

   public double getFluidJumpThreshold() {
      return 0.4;
   }

   @Override
   public boolean canHide() {
      if (this.isTame()) {
         return false;
      } else {
         AABB area = this.getBoundingBox().inflate(5.0, 3.0, 5.0);
         if (this.level() instanceof ServerLevel serverLevel) {
            List<Player> players = serverLevel.getNearbyPlayers(
               TargetingConditions.forNonCombat()
                  .range(5.0)
                  .selector(
                     (livingEntity, level) -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(livingEntity)
                        && !livingEntity.isDiscrete()
                        && !livingEntity.isHolding(TEMPT_ITEMS)
                  ),
               this,
               area
            );
            return !players.isEmpty();
         } else {
            return !this.level()
               .getEntitiesOfClass(
                  Player.class,
                  area,
                  player -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(player)
                     && !player.isDiscrete()
                     && !player.isHolding(TEMPT_ITEMS)
                     && this.distanceToSqr(player) <= 25.0
               )
               .isEmpty();
         }
      }
   }

   public void knockback(double strength, double x, double z, @NotNull DamageSource source, float damage, boolean comesFromEffect) {
      if (this.isBaby()) {
         super.knockback(strength / Math.max(1.0 - this.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.01), x, z, source, damage, comesFromEffect);
      } else {
         super.knockback(!this.isInSittingPose() && !this.canHide() ? strength : strength / 4.0, x, z, source, damage, comesFromEffect);
      }
   }

   public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
      return super.hurtServer(level, source, this.canHide() ? amount * 0.8F : amount);
   }

   public void setTame(boolean tamed, boolean applyTameEffects) {
      super.setTame(tamed, applyTameEffects);
      if (tamed) {
         Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(30.0);
         this.setHealth(30.0F);
      } else {
         Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(20.0);
      }

      Objects.requireNonNull(this.getAttribute(Attributes.ATTACK_DAMAGE)).setBaseValue(4.0);
   }

   @NotNull
   public InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
      ItemStack itemStack = player.getItemInHand(hand);
      InteractionResult whistle = FollowingPet.tryWhistle(this, player, hand);
      if (whistle != null) {
         return whistle;
      }

      if (this.level().isClientSide()) {
         if (this.isTame() && this.isOwnedBy(player)) {
            return InteractionResult.SUCCESS;
         } else {
            return (InteractionResult)(!this.isFood(itemStack) || !(this.getHealth() < this.getMaxHealth()) && this.isTame()
               ? InteractionResult.PASS
               : InteractionResult.SUCCESS);
         }
      } else {
         if (this.isTame()) {
            if (this.isOwnedBy(player)) {
               if (this.isFood(itemStack) && this.getHealth() < this.getMaxHealth()) {
                  this.usePlayerItem(player, hand, itemStack);
                  this.heal(3.0F);
                  return InteractionResult.CONSUME;
               }

               InteractionResult interactionResult2 = super.mobInteract(player, hand);
               if (!interactionResult2.consumesAction() || this.isBaby()) {
                  this.setOrderedToSit(!this.isOrderedToSit());
               }

               return interactionResult2;
            }
         } else if (this.isFood(itemStack)) {
            this.usePlayerItem(player, hand, itemStack);
            if (this.random.nextInt(3) == 0) {
               this.tame(player);
               this.setOrderedToSit(true);
               this.level().broadcastEntityEvent(this, (byte)7);
            } else {
               this.level().broadcastEntityEvent(this, (byte)6);
            }

            this.setPersistenceRequired();
            return InteractionResult.CONSUME;
         }

         InteractionResult interactionResult;
         if ((interactionResult = super.mobInteract(player, hand)).consumesAction()) {
            this.setPersistenceRequired();
         }

         return interactionResult;
      }
   }

   public void aiStep() {
      super.aiStep();
      BlockPos pos = this.blockPosition();
      if (this.isAlive()
         && this.isLayingEgg()
         && this.layEggCounter >= 1
         && this.layEggCounter % 5 == 0
         && this.level().getBlockState(pos.below()).is(this.getEggLayableBlockTag())) {
         this.level().levelEvent(2001, pos, Block.getId(this.level().getBlockState(pos.below())));
      }
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return this.isBaby() ? NaturalistSoundEvents.TORTOISE_AMBIENT_BABY.get() : NaturalistSoundEvents.TORTOISE_AMBIENT.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return this.isBaby() ? NaturalistSoundEvents.TORTOISE_HURT_BABY.get() : NaturalistSoundEvents.TORTOISE_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return this.isBaby() ? NaturalistSoundEvents.TORTOISE_DEATH_BABY.get() : NaturalistSoundEvents.TORTOISE_DEATH.get();
   }

   public float getVoicePitch() {
      return NaturalistAnimal.defaultVoicePitch(this.random);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   private void setupAnimationStates() {
      boolean sitting = this.isInSittingPose();
      boolean layingEgg = this.isLayingEgg();
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      this.hurtAnimationState.animateWhen(this.hurtTime > 0, this.tickCount);
      this.hideAnimationState.animateWhen(this.canHide(), this.tickCount);
      this.sitAnimationState.animateWhen(sitting, this.tickCount);
      this.digAnimationState.animateWhen(!sitting && layingEgg, this.tickCount);
      this.walkAnimationState.animateWhen(!sitting && !layingEgg && moving, this.tickCount);
      this.idleAnimationState.animateWhen(!sitting && !layingEgg && !moving, this.tickCount);
   }
}
