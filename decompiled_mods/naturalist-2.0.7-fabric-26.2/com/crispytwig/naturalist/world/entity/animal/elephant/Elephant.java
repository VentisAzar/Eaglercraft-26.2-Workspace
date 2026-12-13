package com.crispytwig.naturalist.world.entity.animal.elephant;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.world.entity.IKMount;
import com.crispytwig.naturalist.world.entity.PetTargeting;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.TerrainLegSolver;
import com.crispytwig.naturalist.world.entity.ai.goal.BabyHurtByTargetGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.BabyPanicGoal;
import com.crispytwig.naturalist.world.entity.ai.goal.DistancedFollowParentGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.inventory.ElephantInventoryMenu;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.AgeableMob.AgeableMobGroupData;
import net.minecraft.world.entity.Entity.MoveFunction;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Elephant extends TamableAnimal implements NeutralMob, IKMount, DataDrivenVariantAnimal {
   private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.MELON_SLICE);
   private static final int INVENTORY_SIZE = 27;
   private static final int CAKES_TO_TAME = 5;
   private static final int SWING_ANIM_TICKS = 25;
   private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Elephant.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(Elephant.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> CHESTED = SynchedEntityData.defineId(Elephant.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Long> DATA_ANGER_END_TIME = SynchedEntityData.defineId(Elephant.class, EntityDataSerializers.LONG);
   private static final EntityDataAccessor<ItemStack> BANNER = SynchedEntityData.defineId(Elephant.class, EntityDataSerializers.ITEM_STACK);
   private final SimpleContainer inventory = new SimpleContainer(27);
   private int tamingFood;
   @Nullable
   private EntityReference<LivingEntity> persistentAngerTarget;
   public final TerrainLegSolver legSolver = new TerrainLegSolver(1.0F, 0.5F, 0.9F);
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState runAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState swingAnimationState = SmoothAnimationState.instant();
   private int swingAnimTicks;
   public float bannerLift;
   public float bannerLiftO;
   public float bannerSwing;
   public float bannerSwingO;

   public Elephant(EntityType<? extends TamableAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static @NotNull Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 100.0)
         .add(Attributes.MOVEMENT_SPEED, 0.2)
         .add(Attributes.ATTACK_DAMAGE, 12.0)
         .add(Attributes.ATTACK_KNOCKBACK, 1.5)
         .add(Attributes.KNOCKBACK_RESISTANCE, 0.75)
         .add(Attributes.FOLLOW_RANGE, 15.0)
         .add(Attributes.STEP_HEIGHT, 1.0);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
      builder.define(DATA_ANGER_END_TIME, -1L);
      builder.define(SADDLED, false);
      builder.define(CHESTED, false);
      builder.define(BANNER, ItemStack.EMPTY);
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/elephant/elephant.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   public boolean isSaddled() {
      return (Boolean)this.entityData.get(SADDLED);
   }

   public void setSaddled(boolean saddled) {
      this.entityData.set(SADDLED, saddled);
   }

   public boolean isChested() {
      return (Boolean)this.entityData.get(CHESTED);
   }

   public void setChested(boolean chested) {
      this.entityData.set(CHESTED, chested);
   }

   public ItemStack getBanner() {
      return (ItemStack)this.entityData.get(BANNER);
   }

   public void setBanner(ItemStack stack) {
      this.entityData.set(BANNER, stack.copyWithCount(1));
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      this.addPersistentAngerSaveData(output);
      output.putBoolean("Saddled", this.isSaddled());
      output.putBoolean("Chested", this.isChested());
      output.putInt("TamingFood", this.tamingFood);
      NonNullList<ItemStack> items = NonNullList.withSize(this.inventory.getContainerSize(), ItemStack.EMPTY);

      for (int i = 0; i < items.size(); i++) {
         items.set(i, this.inventory.getItem(i));
      }

      ContainerHelper.saveAllItems(output, items);
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.readPersistentAngerSaveData(this.level(), input);
      this.setSaddled(input.getBooleanOr("Saddled", false));
      this.setChested(input.getBooleanOr("Chested", false));
      this.tamingFood = input.getIntOr("TamingFood", 0);
      NonNullList<ItemStack> items = NonNullList.withSize(this.inventory.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(input, items);

      for (int i = 0; i < items.size(); i++) {
         this.inventory.setItem(i, (ItemStack)items.get(i));
      }
   }

   @NotNull
   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData
   ) {
      this.selectVariantForSpawn(level);
      if (spawnData == null) {
         spawnData = new AgeableMobGroupData(true);
      }

      AgeableMobGroupData ageableMobGroupData;
      if ((ageableMobGroupData = (AgeableMobGroupData)spawnData).getGroupSize() > 1) {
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
      Elephant baby = (Elephant)NaturalistEntityTypes.ELEPHANT.get().create(serverLevel, EntitySpawnReason.BREEDING);
      if (baby != null) {
         baby.setVariantString(this.getOffspringVariantId(ageableMob, this.random));
      }

      return baby;
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new AvoidEntityGoal(this, Bee.class, 8.0F, 1.3, 1.3));
      this.goalSelector.addGoal(2, new Elephant.ElephantMeleeAttackGoal(this, 1.2, true));
      this.goalSelector.addGoal(3, new BabyPanicGoal(this, 1.25));
      this.goalSelector.addGoal(4, new DistancedFollowParentGoal(this, 1.2, 24.0, 6.0, 12.0));
      this.goalSelector.addGoal(5, new BreedGoal(this, 1.0));
      this.goalSelector.addGoal(6, new TemptGoal(this, 1.0, FOOD_ITEMS, false));
      this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
      this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new BabyHurtByTargetGoal(this));
      this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, 10, true, false, this::isAngryAt));
      this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal(this, false));
   }

   public void travel(@NotNull Vec3 travelVector) {
      if (this.isAlive()) {
         LivingEntity livingEntity = this.getControllingPassenger();
         if (this.isVehicle() && livingEntity != null) {
            this.setYRot(livingEntity.getYRot());
            this.yRotO = this.getYRot();
            this.setXRot(livingEntity.getXRot() * 0.5F);
            this.setRot(this.getYRot(), this.getXRot());
            this.yHeadRot = this.getYRot();
            this.yBodyRot = Mth.rotLerp(0.35F, this.yBodyRot, this.getYRot());
            float f = livingEntity.xxa * 0.5F;
            float g = livingEntity.zza;
            if (this.isLocalInstanceAuthoritative()) {
               this.setSpeed((float)this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.3F);
               super.travel(new Vec3(f, travelVector.y, g));
            } else if (livingEntity instanceof Player) {
               this.setDeltaMovement(Vec3.ZERO);
            }

            this.calculateEntityAnimation(false);
         } else {
            super.travel(travelVector);
         }
      }
   }

   public boolean isPushable() {
      return !this.isVehicle();
   }

   protected boolean isImmobile() {
      return super.isImmobile() && this.isVehicle();
   }

   public void knockback(double strength, double x, double z, @NotNull DamageSource source, float damage, boolean comesFromEffect) {
      super.knockback(NaturalistAnimal.babyKnockbackStrength(this, strength), x, z, source, damage, comesFromEffect);
   }

   public int getMaxHeadYRot() {
      return 35;
   }

   public boolean doHurtTarget(@NotNull ServerLevel level, @NotNull Entity target) {
      DamageSource damageSource = target.damageSources().mobAttack(this);
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
      boolean shouldHurt = target.hurtServer(level, damageSource, damage);
      if (shouldHurt && target instanceof LivingEntity livingEntity) {
         Vec3 knockbackDirection = new Vec3(this.blockPosition().getX() - target.getX(), 0.0, this.blockPosition().getZ() - target.getZ()).normalize();
         float shieldBlockModifier = NaturalistAnimal.isBlockedByItem(livingEntity, damageSource, Math.max(damage, 1.0F)) ? 0.5F : 1.0F;
         livingEntity.knockback(shieldBlockModifier * 3.0, knockbackDirection.x(), knockbackDirection.z(), damageSource, damage);
         double knockbackResistance = Math.max(0.0, 1.0 - livingEntity.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
         livingEntity.setDeltaMovement(livingEntity.getDeltaMovement().add(0.0, 0.5 * knockbackResistance, 0.0));
      }

      this.playSound(SoundEvents.RAVAGER_ATTACK, 1.0F, 1.0F);
      return shouldHurt;
   }

   public boolean canAttack(@NotNull LivingEntity target) {
      return PetTargeting.protectsOwnedPet(this, target) && super.canAttack(target);
   }

   public void startPersistentAngerTimer() {
      this.setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
   }

   public void setPersistentAngerEndTime(long endTime) {
      this.entityData.set(DATA_ANGER_END_TIME, endTime);
   }

   public long getPersistentAngerEndTime() {
      return (Long)this.entityData.get(DATA_ANGER_END_TIME);
   }

   public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
      this.persistentAngerTarget = target;
   }

   @Nullable
   public EntityReference<LivingEntity> getPersistentAngerTarget() {
      return this.persistentAngerTarget;
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!this.isBaby() && this.isVehicle()) {
         return super.mobInteract(player, hand);
      }

      if (!this.isTame()) {
         if (this.isBaby() && stack.is(Items.CAKE)) {
            if (!this.level().isClientSide()) {
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               if (++this.tamingFood >= 5) {
                  this.tame(player);
                  this.level().broadcastEntityEvent(this, (byte)7);
               } else {
                  this.level().broadcastEntityEvent(this, (byte)6);
               }
            }

            return InteractionResult.SUCCESS;
         } else {
            return super.mobInteract(player, hand);
         }
      } else {
         if (this.isOwnedBy(player)) {
            if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
               if (!player.getAbilities().instabuild) {
                  stack.shrink(1);
               }

               this.heal(4.0F);
               return InteractionResult.SUCCESS;
            }

            if (!this.isBaby() && stack.is(Items.SHEARS)) {
               if (this.isChested()) {
                  if (!this.level().isClientSide()) {
                     this.popItem(new ItemStack(Items.CHEST));

                     for (int i = 0; i < 25; i++) {
                        this.popItem(this.inventory.getItem(i));
                        this.inventory.setItem(i, ItemStack.EMPTY);
                     }

                     this.setChested(false);
                     stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                     this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                     this.gameEvent(GameEvent.SHEAR, player);
                  }

                  return InteractionResult.SUCCESS;
               }

               if (this.isSaddled()) {
                  if (!this.level().isClientSide()) {
                     ItemStack saddleStack = this.inventory.getItem(25);
                     this.popItem(saddleStack.isEmpty() ? new ItemStack(Items.SADDLE) : saddleStack.copy());
                     this.inventory.setItem(25, ItemStack.EMPTY);
                     this.setSaddled(false);
                     stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                     this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                     this.gameEvent(GameEvent.SHEAR, player);
                  }

                  return InteractionResult.SUCCESS;
               }
            }

            if (!this.isBaby() && !this.isChested() && stack.is(Items.CHEST)) {
               if (!this.level().isClientSide()) {
                  this.setChested(true);
                  if (!player.getAbilities().instabuild) {
                     stack.shrink(1);
                  }

                  this.playSound(SoundEvents.MULE_CHEST, 1.0F, 1.0F);
               }

               return InteractionResult.SUCCESS;
            }

            if (!this.isBaby() && stack.is(Items.SADDLE) && !this.isSaddled()) {
               if (!this.level().isClientSide()) {
                  this.inventory.setItem(25, stack.copyWithCount(1));
                  if (!player.getAbilities().instabuild) {
                     stack.shrink(1);
                  }

                  this.setSaddled(true);
                  this.playSound((SoundEvent)SoundEvents.HORSE_SADDLE.value(), 1.0F, 1.0F);
               }

               return InteractionResult.SUCCESS;
            }

            if (!this.isBaby() && player.isSecondaryUseActive()) {
               this.openCustomInventory(player);
               return InteractionResult.SUCCESS;
            }

            if (!this.isBaby() && this.isSaddled() && stack.isEmpty()) {
               this.doPlayerRide(player);
               return InteractionResult.SUCCESS;
            }
         }

         return super.mobInteract(player, hand);
      }
   }

   protected void doPlayerRide(@NotNull Player player) {
      if (!this.level().isClientSide()) {
         player.setYRot(this.getYRot());
         player.setXRot(this.getXRot());
         player.startRiding(this);
      }
   }

   @Nullable
   public LivingEntity getControllingPassenger() {
      return this.getFirstPassenger() instanceof LivingEntity livingEntity ? livingEntity : null;
   }

   protected void positionRider(@NotNull Entity passenger, @NotNull MoveFunction callback) {
      super.positionRider(passenger, callback);
      if (passenger instanceof LivingEntity livingEntity) {
         livingEntity.yBodyRot = this.yBodyRot;
      }
   }

   @NotNull
   protected Vec3 getPassengerAttachmentPoint(@NotNull Entity entity, @NotNull EntityDimensions dimensions, float partialTick) {
      return new Vec3(0.0, this.getBbHeight() * 0.92, -0.1);
   }

   @Nullable
   private Vec3 getDismountLocationInDirection(Vec3 direction, LivingEntity passenger) {
      double d = this.getX() + direction.x;
      double e = this.getBoundingBox().minY;
      double f = this.getZ() + direction.z;
      MutableBlockPos mutableBlockPos = new MutableBlockPos();
      UnmodifiableIterator var10 = passenger.getDismountPoses().iterator();

      while (var10.hasNext()) {
         Pose pose = (Pose)var10.next();
         mutableBlockPos.set(d, e, f);
         double g = this.getBoundingBox().maxY + 0.75;

         do {
            double h = this.level().getBlockFloorHeight(mutableBlockPos);
            if (mutableBlockPos.getY() + h > g) {
               break;
            }

            Vec3 vec3;
            if (DismountHelper.isBlockFloorValid(h)
               && DismountHelper.canDismountTo(
                  this.level(), passenger, passenger.getLocalBoundsForPose(pose).move(vec3 = new Vec3(d, mutableBlockPos.getY() + h, f))
               )) {
               passenger.setPose(pose);
               return vec3;
            }

            mutableBlockPos.move(Direction.UP);
         } while (mutableBlockPos.getY() < g);
      }

      return null;
   }

   @NotNull
   public Vec3 getDismountLocationForPassenger(@NotNull LivingEntity passenger) {
      Vec3 vec3 = AbstractHorse.getCollisionHorizontalEscapeVector(
         this.getBbWidth(), passenger.getBbWidth(), this.getYRot() + (passenger.getMainArm() == HumanoidArm.RIGHT ? 90.0F : -90.0F)
      );
      Vec3 vec32 = this.getDismountLocationInDirection(vec3, passenger);
      if (vec32 != null) {
         return vec32;
      }

      Vec3 vec33 = AbstractHorse.getCollisionHorizontalEscapeVector(
         this.getBbWidth(), passenger.getBbWidth(), this.getYRot() + (passenger.getMainArm() == HumanoidArm.LEFT ? 90.0F : -90.0F)
      );
      Vec3 vec34 = this.getDismountLocationInDirection(vec33, passenger);
      return vec34 != null ? vec34 : this.position();
   }

   private void openCustomInventory(Player player) {
      if (this.level().isClientSide()) {
         ElephantInventoryMenu.clientOpenEntityId = this.getId();
      } else {
         if (this.isTame()) {
            player.openMenu(new SimpleMenuProvider((id, inv, p) -> new ElephantInventoryMenu(id, inv, this.inventory, this), this.getDisplayName()));
         }
      }
   }

   protected void dropEquipment(@NotNull ServerLevel level) {
      super.dropEquipment(level);
      if (this.isChested()) {
         this.popItem(new ItemStack(Items.CHEST));
      }

      for (int i = 0; i < this.inventory.getContainerSize(); i++) {
         this.popItem(this.inventory.getItem(i));
      }

      this.inventory.clearContent();
      this.setSaddled(false);
      this.setChested(false);
      this.setBanner(ItemStack.EMPTY);
   }

   private void popItem(ItemStack stack) {
      if (!stack.isEmpty()) {
         if (this.level() instanceof ServerLevel serverLevel) {
            ItemEntity item = this.spawnAtLocation(serverLevel, stack, this.getBbHeight());
            if (item != null) {
               item.setDeltaMovement(item.getDeltaMovement().add(0.0, 0.15, 0.0));
            }
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.legSolver.update(this, this.getScale() * (this.isBaby() ? 0.5F : 1.0F));
         this.setupAnimationStates();
         this.updateBannerPhysics();
      }
   }

   public void aiStep() {
      super.aiStep();
      if (this.level() instanceof ServerLevel serverLevel) {
         this.updatePersistentAnger(serverLevel, true);
      }
   }

   public void customServerAiStep(@NotNull ServerLevel level) {
      super.customServerAiStep(level);
      this.setSaddled(!this.inventory.getItem(25).isEmpty());
      ItemStack banner = this.inventory.getItem(26);
      if (!ItemStack.isSameItemSameComponents(banner, this.getBanner())) {
         this.setBanner(banner);
      }

      if (this.isVehicle()) {
         this.setSprinting(false);
      } else if (this.getMoveControl().hasWanted()) {
         this.setSprinting(this.getMoveControl().getSpeedModifier() > 1.0);
      } else {
         this.setSprinting(false);
      }
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return this.isBaby() ? NaturalistSoundEvents.ELEPHANT_AMBIENT_BABY.get() : NaturalistSoundEvents.ELEPHANT_AMBIENT.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return this.isBaby() ? NaturalistSoundEvents.ELEPHANT_HURT_BABY.get() : NaturalistSoundEvents.ELEPHANT_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return this.isBaby() ? NaturalistSoundEvents.ELEPHANT_DEATH_BABY.get() : NaturalistSoundEvents.ELEPHANT_DEATH.get();
   }

   public float getVoicePitch() {
      return NaturalistAnimal.defaultVoicePitch(this.random);
   }

   private void setupAnimationStates() {
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      if (this.swinging && this.swingAnimTicks <= 0) {
         this.swingAnimTicks = 25;
      } else if (this.swingAnimTicks > 0) {
         this.swingAnimTicks--;
      }

      this.swingAnimationState.animateWhen(this.swingAnimTicks > 0, this.tickCount);
      this.walkAnimationState.animateWhen(moving && !this.isSprinting(), this.tickCount);
      this.runAnimationState.animateWhen(moving && this.isSprinting(), this.tickCount);
      this.idleAnimationState.animateWhen(!moving, this.tickCount);
   }

   private void updateBannerPhysics() {
      Vec3 velocity = this.getDeltaMovement().yRot(this.yBodyRot * (float) (Math.PI / 180.0));
      float liftTarget = (float)velocity.z * 120.0F + Math.max(this.getRenderPitch() * (180.0F / (float)Math.PI), 0.0F);
      float swingTarget = Mth.degreesDifference(this.yBodyRotO, this.yBodyRot) * 1.5F - (float)velocity.x * 160.0F;
      this.bannerLiftO = this.bannerLift;
      this.bannerSwingO = this.bannerSwing;
      this.bannerLift = this.bannerLift + (Mth.clamp(liftTarget, -35.0F, 35.0F) - this.bannerLift) * 0.15F;
      this.bannerSwing = this.bannerSwing + (Mth.clamp(swingTarget, -20.0F, 20.0F) - this.bannerSwing) * 0.15F;
   }

   @Override
   public float getRenderPitch() {
      return this.legSolver.renderPitch;
   }

   @Override
   public float getRenderRoll() {
      return this.legSolver.renderRoll;
   }

   static class ElephantMeleeAttackGoal extends MeleeAttackGoal {
      public ElephantMeleeAttackGoal(PathfinderMob pathfinderMob, double speedMultiplier, boolean followingTargetEvenIfNotSeen) {
         super(pathfinderMob, speedMultiplier, followingTargetEvenIfNotSeen);
      }

      protected void checkAndPerformAttack(@NotNull LivingEntity target) {
         if (this.mob.distanceToSqr(target) <= Mth.square(this.mob.getBbWidth()) && this.isTimeToAttack()) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.mob.doHurtTarget(getServerLevel(this.mob), target);
         }
      }
   }
}
