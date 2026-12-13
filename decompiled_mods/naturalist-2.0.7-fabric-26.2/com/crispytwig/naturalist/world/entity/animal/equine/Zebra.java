package com.crispytwig.naturalist.world.entity.animal.equine;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import java.util.EnumSet;
import java.util.Objects;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Zebra extends AbstractChestedHorse implements DataDrivenVariantAnimal {
   private static final Ingredient FOOD_ITEMS = Ingredient.of(
      new ItemLike[]{Items.WHEAT, Items.SUGAR, Blocks.HAY_BLOCK.asItem(), Items.APPLE, Items.GOLDEN_CARROT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE}
   );
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Zebra.class, EntityDataSerializers.STRING);
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState runAnimationState = new SmoothAnimationState();

   public Zebra(@NotNull EntityType<? extends AbstractChestedHorse> entityType, @NotNull Level level) {
      super(entityType, level);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/zebra.png");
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

   protected void randomizeAttributes(@NotNull RandomSource randomSource) {
      Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(this.generateRandomMaxHealth(randomSource));
      Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).setBaseValue(this.generateRandomSpeed(randomSource));
      Objects.requireNonNull(this.getAttribute(Attributes.JUMP_STRENGTH)).setBaseValue(this.generateRandomJumpStrength(randomSource));
   }

   protected float generateRandomMaxHealth(@NotNull RandomSource randomSource) {
      return 15.0F + randomSource.nextInt(8) + randomSource.nextInt(9);
   }

   protected double generateRandomJumpStrength(RandomSource randomSource) {
      return 0.4F + randomSource.nextDouble() * 0.1;
   }

   protected double generateRandomSpeed(@NotNull RandomSource randomSource) {
      return (0.5 + randomSource.nextDouble() * 0.3 + randomSource.nextDouble() * 0.3 + randomSource.nextDouble() * 0.3) * 0.25;
   }

   public boolean canMate(@NotNull Animal otherAnimal) {
      if (otherAnimal == this) {
         return false;
      } else {
         return !(otherAnimal instanceof Zebra zebra) ? false : this.canParent() && zebra.canParent();
      }
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel serverLevel, @NotNull AgeableMob ageableMob) {
      AbstractHorse zebra = (AbstractHorse)NaturalistEntityTypes.ZEBRA.get().create(serverLevel, EntitySpawnReason.BREEDING);
      assert zebra != null;
      if (zebra instanceof Zebra baby) {
         baby.setVariantString(this.getOffspringVariantId(ageableMob, this.random));
      }

      this.setOffspringAttributes(ageableMob, zebra);
      return zebra;
   }

   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      this.selectVariantForSpawn(level);
      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new PanicGoal(this, 1.25));
      this.goalSelector.addGoal(1, new Zebra.ZebraRunAroundGoal(this, 1.6));
      this.goalSelector.addGoal(2, new BreedGoal(this, 1.0, AbstractHorse.class));
      this.goalSelector.addGoal(3, new Zebra.ZebraTemptGoal(this, 1.25, FOOD_ITEMS, true));
      this.goalSelector.addGoal(4, new Zebra.ZebraAvoidPlayersGoal(this, 16.0F, 1.6, 1.6));
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.0));
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
   }

   protected void customServerAiStep(@NotNull ServerLevel level) {
      super.customServerAiStep(level);
      if (!this.isTamed() && this.getFirstPassenger() instanceof Player player && this.random.nextInt(50) == 0) {
         if (this.random.nextInt(this.getMaxTemper()) < this.getTemper()) {
            this.tameWithName(player);
            return;
         }

         this.modifyTemper(5);
         this.ejectPassengers();
         this.makeMad();
         level.broadcastEntityEvent(this, (byte)6);
      }
   }

   protected float getWaterSlowDown() {
      return 0.96F;
   }

   protected SoundEvent getAmbientSound() {
      return NaturalistSoundEvents.ZEBRA_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return NaturalistSoundEvents.ZEBRA_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.ZEBRA_DEATH.get();
   }

   @Nullable
   protected SoundEvent getEatingSound() {
      return NaturalistSoundEvents.ZEBRA_EAT.get();
   }

   protected SoundEvent getAngrySound() {
      return NaturalistSoundEvents.ZEBRA_ANGRY.get();
   }

   protected void playGallopSound(@NotNull SoundType soundType) {
      super.playGallopSound(soundType);
      if (this.random.nextInt(10) == 0) {
         this.playSound(NaturalistSoundEvents.ZEBRA_BREATHE.get(), soundType.getVolume() * 0.6F, soundType.getPitch());
      }
   }

   protected void playJumpSound() {
      this.playSound(NaturalistSoundEvents.ZEBRA_JUMP.get(), 0.4F, 1.0F);
   }

   protected void playChestEquipsSound() {
      this.playSound(SoundEvents.MULE_CHEST, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   private void setupAnimationStates() {
      double horizontalSpeedSqr = this.getDeltaMovement().horizontalDistanceSqr();
      boolean moving = horizontalSpeedSqr > 1.0E-6;
      boolean running = this.isSprinting() || horizontalSpeedSqr > 0.01;
      this.walkAnimationState.animateWhen(moving && !running, this.tickCount);
      this.runAnimationState.animateWhen(moving && running, this.tickCount);
      this.idleAnimationState.animateWhen(!moving, this.tickCount);
   }

   static class ZebraAvoidPlayersGoal extends AvoidEntityGoal<Player> {
      private final Zebra zebra;

      public ZebraAvoidPlayersGoal(Zebra zebra, float maxDistance, double walkSpeed, double sprintSpeed) {
         super(zebra, Player.class, maxDistance, walkSpeed, sprintSpeed, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test);
         this.zebra = zebra;
      }

      public boolean canUse() {
         return !this.zebra.isTamed() && !this.zebra.isVehicle() && super.canUse();
      }

      public boolean canContinueToUse() {
         return !this.zebra.isTamed() && !this.zebra.isVehicle() && super.canContinueToUse();
      }
   }

   static class ZebraRunAroundGoal extends Goal {
      private final Zebra zebra;
      private final double speedModifier;
      private Vec3 target = Vec3.ZERO;
      private int runTime;

      public ZebraRunAroundGoal(Zebra zebra, double speedModifier) {
         this.zebra = zebra;
         this.speedModifier = speedModifier;
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         return !this.zebra.isTamed() && this.zebra.getFirstPassenger() instanceof Player;
      }

      public boolean canContinueToUse() {
         return this.canUse() && this.runTime > 0 && this.zebra.distanceToSqr(this.target.x, this.zebra.getY(), this.target.z) > 1.0;
      }

      public boolean requiresUpdateEveryTick() {
         return true;
      }

      public void start() {
         Vec3 pos = DefaultRandomPos.getPos(this.zebra, 5, 4);
         if (pos == null) {
            float angle = this.zebra.getRandom().nextFloat() * (float) (Math.PI * 2);
            double distance = 3.0 + this.zebra.getRandom().nextDouble() * 2.0;
            pos = this.zebra.position().add(Mth.cos(angle) * distance, 0.0, Mth.sin(angle) * distance);
         }

         this.target = pos;
         this.runTime = this.adjustedTickDelay(60);
         this.zebra.getNavigation().moveTo(pos.x, pos.y, pos.z, this.speedModifier);
      }

      public void stop() {
         this.zebra.getNavigation().stop();
      }

      public void tick() {
         this.runTime--;
         if (this.zebra.getNavigation().isDone()) {
            this.zebra.getMoveControl().setWantedPosition(this.target.x, this.target.y, this.target.z, this.speedModifier);
         }
      }
   }

   static class ZebraTemptGoal extends TemptGoal {
      private final Zebra zebra;

      public ZebraTemptGoal(Zebra zebra, double speedModifier, Ingredient items, boolean canScare) {
         super(zebra, speedModifier, items, canScare);
         this.zebra = zebra;
      }

      public boolean canUse() {
         return !this.zebra.isVehicle() && super.canUse();
      }

      protected boolean canScare() {
         return super.canScare() && !this.zebra.isTamed();
      }
   }
}
