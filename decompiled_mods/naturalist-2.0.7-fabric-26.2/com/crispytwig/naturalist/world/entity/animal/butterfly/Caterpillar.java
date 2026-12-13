package com.crispytwig.naturalist.world.entity.animal.butterfly;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.world.entity.Catchable;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.animal.ClimbingAnimal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.level.block.ChrysalisBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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

public class Caterpillar extends ClimbingAnimal implements Catchable, DataDrivenVariantAnimal {
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Caterpillar.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> FROM_HAND = SynchedEntityData.defineId(Caterpillar.class, EntityDataSerializers.BOOLEAN);
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState crawlAnimationState = new SmoothAnimationState();

   public Caterpillar(EntityType<? extends NaturalistAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 3.0).add(Attributes.MOVEMENT_SPEED, 0.1F);
   }

   @Override
   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
      builder.define(FROM_HAND, false);
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/caterpillar.png");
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

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return !this.hasCustomName();
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putBoolean("FromHand", this.fromHand());
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.setFromHand(input.getBooleanOr("FromHand", false));
   }

   @Override
   public void saveToHandTag(ItemStack stack) {
      Catchable.saveDefaultDataToHandTag(this, stack);
      CompoundTag compoundTag = ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
      this.saveVariant(compoundTag);
      compoundTag.putInt("Age", this.getAge());
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(compoundTag));
   }

   @Override
   public void loadFromHandTag(CompoundTag tag) {
      Catchable.loadDefaultDataFromHandTag(this, tag);
      this.loadVariant(tag);
      tag.getInt("Age").ifPresent(this::setAge);
   }

   @Override
   public ItemStack getCaughtItemStack() {
      return new ItemStack((ItemLike)NaturalistRegistry.CATERPILLAR.get());
   }

   @Override
   public SoundEvent getPickupSound() {
      return null;
   }

   @NotNull
   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData
   ) {
      this.selectVariantForSpawn(level);
      this.setAge(0);
      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public boolean isFood(@NotNull ItemStack stack) {
      return this.isBaby() && stack.is(BlockItemTags.FLOWERS.item());
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel serverLevel, @NotNull AgeableMob ageableMob) {
      return null;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new Caterpillar.CocoonGoal(this, 1.0, 5, 2));
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 1.0));
   }

   @Override
   protected float getClimbSpeedMultiplier() {
      return 0.5F;
   }

   public float getAgeScale() {
      return 1.0F;
   }

   public boolean causeFallDamage(double fallDistance, float multiplier, @NotNull DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      return Catchable.catchAnimal(player, hand, this, true).orElse(super.mobInteract(player, hand));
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
      this.crawlAnimationState.animateWhen(moving, this.tickCount);
      this.idleAnimationState.animateWhen(!moving, this.tickCount);
   }

   protected void doPush(@NotNull Entity entity) {
   }

   public boolean canUsePortal(boolean allowPassengers) {
      return false;
   }

   private static class CocoonGoal extends MoveToBlockGoal {
      private final Caterpillar caterpillar;
      @NotNull
      private Direction facing = Direction.NORTH;
      private BlockPos logPos = BlockPos.ZERO;

      public CocoonGoal(Caterpillar mob, double speedModifier, int searchRange, int verticalSearchRange) {
         super(mob, speedModifier, searchRange, verticalSearchRange);
         this.caterpillar = mob;
      }

      public boolean canUse() {
         return !this.caterpillar.isBaby() && super.canUse();
      }

      protected boolean isValidTarget(LevelReader level, @NotNull BlockPos pos) {
         if (level.getBlockState(pos).isAir()) {
            for (Direction direction : Plane.HORIZONTAL) {
               if (level.getBlockState(pos.relative(direction)).is(BlockTags.LOGS) && level.getBlockState(pos.relative(direction).below()).is(BlockTags.LOGS)) {
                  this.facing = direction;
                  this.logPos = pos.relative(direction);
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      }

      public void tick() {
         BlockPos targetPos = this.getMoveToTarget();
         if (!targetPos.closerToCenterThan(this.caterpillar.position(), this.acceptedDistance())) {
            this.tryTicks++;
            if (this.shouldRecalculatePath()) {
               this.caterpillar.getNavigation().moveTo(targetPos.getX() + 0.5, targetPos.getY(), targetPos.getZ() + 0.5, this.speedModifier);
            }
         } else {
            this.tryTicks--;
         }

         this.caterpillar
            .getLookControl()
            .setLookAt(this.logPos.getX() + 0.5, this.logPos.getY() + 1, this.logPos.getZ() + 0.5, 10.0F, this.caterpillar.getMaxHeadXRot());
         Level level = this.caterpillar.level();
         if (this.isValidTarget(level, this.caterpillar.blockPosition())) {
            if (!level.isClientSide()) {
               ((ServerLevel)level)
                  .sendParticles(
                     new BlockParticleOption(ParticleTypes.BLOCK, ((ChrysalisBlock)NaturalistRegistry.CHRYSALIS_BLOCK.get()).defaultBlockState()),
                     this.caterpillar.getX(),
                     this.caterpillar.getY(),
                     this.caterpillar.getZ(),
                     50,
                     this.caterpillar.getBbWidth() / 4.0F,
                     this.caterpillar.getBbHeight() / 4.0F,
                     this.caterpillar.getBbWidth() / 4.0F,
                     0.05
                  );
            }

            this.caterpillar.discard();
            level.setBlockAndUpdate(
               this.caterpillar.blockPosition(),
               (BlockState)((ChrysalisBlock)NaturalistRegistry.CHRYSALIS_BLOCK.get()).defaultBlockState().setValue(ChrysalisBlock.FACING, this.facing)
            );
            level.playSound(
               null, this.caterpillar.blockPosition(), SoundEvents.GRASS_PLACE, SoundSource.BLOCKS, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.2F
            );
         }
      }

      protected void moveMobToBlock() {
         this.caterpillar.getNavigation().moveTo(this.logPos.getX() + 0.5, this.logPos.getY() + 1.0, this.logPos.getZ() + 0.5, this.speedModifier);
      }

      @NotNull
      protected BlockPos getMoveToTarget() {
         return this.logPos.above();
      }
   }
}
