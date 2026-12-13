package com.crispytwig.naturalist.world.entity.animal.vulture;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistBlockTags;
import com.crispytwig.naturalist.tags.NaturalistEntityTypeTags;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.ai.goal.FlyingWanderGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Vulture extends PathfinderMob implements DataDrivenVariantAnimal {
   private static final Ingredient FOOD_ITEMS = Ingredient.of(Items.ROTTEN_FLESH);
   private static final int PERCH_COOLDOWN_AFTER_HURT = 200;
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Vulture.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> PERCHED = SynchedEntityData.defineId(Vulture.class, EntityDataSerializers.BOOLEAN);
   private int ticksSinceEaten;
   private int perchCooldown;
   @Nullable
   private BlockPos perchTarget;
   public final SmoothAnimationState flyAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState sitAnimationState = new SmoothAnimationState();

   public Vulture(EntityType<? extends PathfinderMob> entityType, Level level) {
      super(entityType, level);
      this.moveControl = new FlyingMoveControl(this, 20, true);
      this.setCanPickUpLoot(true);
      this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
      this.setPathfindingMalus(PathType.WATER, -1.0F);
      this.setPathfindingMalus(PathType.WATER_BORDER, 16.0F);
      this.setPathfindingMalus(PathType.COCOA, -1.0F);
      this.setPathfindingMalus(PathType.FENCE, -1.0F);
      this.setPathfindingMalus(PathType.DAMAGING_IN_NEIGHBOR, 0.0F);
      this.setPathfindingMalus(PathType.DAMAGING, 0.0F);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, 14.0)
         .add(Attributes.FLYING_SPEED, 0.6F)
         .add(Attributes.MOVEMENT_SPEED, 0.3F)
         .add(Attributes.ATTACK_DAMAGE, 4.0);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
      builder.define(PERCHED, false);
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/vulture.png");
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
   public BlockPos getPerchTarget() {
      return this.perchTarget;
   }

   public void setPerchTarget(@Nullable BlockPos pos) {
      this.perchTarget = pos;
   }

   public boolean isPerched() {
      return (Boolean)this.entityData.get(PERCHED);
   }

   public void setPerched(boolean perched) {
      this.entityData.set(PERCHED, perched);
   }

   public boolean canPerch() {
      return this.perchCooldown <= 0;
   }

   public static boolean checkVultureSpawnRules(
      EntityType<Vulture> entityType, LevelAccessor state, EntitySpawnReason type, @NotNull BlockPos pos, RandomSource random
   ) {
      return state.getBlockState(pos.below()).is(NaturalistBlockTags.VULTURES_SPAWNABLE_ON) && state.getRawBrightness(pos, 0) > 8;
   }

   public boolean isBaby() {
      return false;
   }

   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      this.selectVariantForSpawn(level);
      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new Vulture.VultureFleePlayerGoal(this, 16.0F, 1.4));
      this.goalSelector.addGoal(1, new Vulture.VultureAttackGoal(this, 1.2F, true));
      this.goalSelector.addGoal(2, new Vulture.VultureSearchForFoodGoal(this, 1.2F, FOOD_ITEMS, 12.0, 24.0));
      this.goalSelector.addGoal(2, new Vulture.VulturePerchOnCactusGoal(this, 1.0, 32, 32));
      this.goalSelector.addGoal(3, new Vulture.HighAltitudeFlyingWanderGoal(this));
      this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
      this.targetSelector
         .addGoal(
            1,
            new NearestAttackableTargetGoal(
               this,
               Monster.class,
               10,
               false,
               false,
               (entity, level) -> entity.is(NaturalistEntityTypeTags.VULTURE_HOSTILES) && !FOOD_ITEMS.test(this.getMainHandItem())
            )
         );
      this.targetSelector
         .addGoal(
            2,
            new NearestAttackableTargetGoal(
               this,
               Player.class,
               10,
               false,
               false,
               (entity, level) -> entity.getHealth() <= 6.0F && !entity.getMainHandItem().isEmpty() && !FOOD_ITEMS.test(this.getMainHandItem())
            )
         );
   }

   @NotNull
   protected PathNavigation createNavigation(@NotNull Level level) {
      Vulture.VulturePathNavigation navigation = new Vulture.VulturePathNavigation(this, level);
      navigation.setCanOpenDoors(false);
      navigation.setCanFloat(true);
      navigation.getNodeEvaluator().setCanPassDoors(true);
      return navigation;
   }

   public boolean causeFallDamage(double fallDistance, float multiplier, @NotNull DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
   }

   public boolean onClimbable() {
      return false;
   }

   public boolean isFlying() {
      return !this.onGround();
   }

   public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
      boolean hurt = super.hurtServer(level, source, amount);
      if (hurt) {
         this.startle(source.getSourcePosition());
      }

      return hurt;
   }

   public boolean doHurtTarget(@NotNull ServerLevel level, @NotNull Entity target) {
      boolean shouldHurt = true;
      float knockback = (float)this.getAttributeValue(Attributes.ATTACK_KNOCKBACK);
      DamageSource damageSource = target.damageSources().mobAttack(this);
      float damage = (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE);
      if (shouldHurt == target.hurtServer(level, damageSource, damage)) {
         if (knockback > 0.0F && target instanceof LivingEntity) {
            ((LivingEntity)target)
               .knockback(
                  knockback * 0.5F,
                  Mth.sin(this.getYRot() * (float) (Math.PI / 180.0)),
                  -Mth.cos(this.getYRot() * (float) (Math.PI / 180.0)),
                  damageSource,
                  damage
               );
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 1.0, 0.6));
         }

         this.setLastHurtMob(target);
      }

      return shouldHurt;
   }

   public boolean canBeAffected(MobEffectInstance effect) {
      return effect.is(MobEffects.HUNGER) ? false : super.canBeAffected(effect);
   }

   public boolean isInvulnerableTo(@NotNull ServerLevel level, @NotNull DamageSource source) {
      return source.equals(this.damageSources().cactus()) || super.isInvulnerableTo(level, source);
   }

   public void startle(@Nullable Vec3 fleeFrom) {
      this.perchCooldown = 200;
      this.setPerched(false);
      double dx = 0.0;
      double dz = 0.0;
      if (fleeFrom != null) {
         Vec3 away = new Vec3(this.getX() - fleeFrom.x, 0.0, this.getZ() - fleeFrom.z);
         if (away.lengthSqr() > 1.0E-4) {
            away = away.normalize();
            dx = away.x * 0.4;
            dz = away.z * 0.4;
         }
      }

      this.setDeltaMovement(dx, 0.5, dz);
      this.needsSync = true;
   }

   protected boolean canDispenserEquipIntoSlot(@NotNull EquipmentSlot slot) {
      return !FOOD_ITEMS.test(this.getMainHandItem());
   }

   public boolean canHoldItem(@NotNull ItemStack stack) {
      return FOOD_ITEMS.test(stack) && !FOOD_ITEMS.test(this.getMainHandItem());
   }

   protected void pickUpItem(@NotNull ServerLevel level, @NotNull ItemEntity itemEntity) {
      ItemStack itemstack = itemEntity.getItem();
      if (this.canHoldItem(itemstack)) {
         if (!this.getMainHandItem().isEmpty() && !FOOD_ITEMS.test(this.getMainHandItem())) {
            this.dropItemStack(this.getMainHandItem());
         }

         this.onItemPickup(itemEntity);
         this.setItemSlot(EquipmentSlot.MAINHAND, itemstack);
         this.take(itemEntity, itemstack.getCount());
         itemEntity.discard();
         this.ticksSinceEaten = 0;
      }
   }

   private void dropItemStack(ItemStack stack) {
      ItemEntity itementity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
      this.level().addFreshEntity(itementity);
   }

   protected void dropAllDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource damageSource) {
      super.dropAllDeathLoot(level, damageSource);
      if (!this.level().isClientSide()) {
         for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack itemStack = this.getItemBySlot(slot);
            if (!itemStack.isEmpty()) {
               this.spawnAtLocation(level, itemStack);
               this.setItemSlot(slot, ItemStack.EMPTY);
            }
         }
      }
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   private void setupAnimationStates() {
      boolean perched = this.isPerched();
      this.sitAnimationState.animateWhen(perched, this.tickCount);
      this.flyAnimationState.animateWhen(!perched, this.tickCount);
   }

   public void aiStep() {
      super.aiStep();
      ProfilerFiller profiler = Profiler.get();
      profiler.push("looting");
      if (this.level() instanceof ServerLevel serverLevel
         && this.canPickUpLoot()
         && this.isAlive()
         && !this.dead
         && (Boolean)serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
         for (ItemEntity itementity : this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(1.0, 1.0, 1.0))) {
            if (!itementity.isRemoved() && !itementity.getItem().isEmpty() && this.wantsToPickUp(serverLevel, itementity.getItem())) {
               this.pickUpItem(serverLevel, itementity);
            }
         }
      }

      profiler.pop();
      if (!this.level().isClientSide() && this.isAlive() && this.isEffectiveAi()) {
         this.ticksSinceEaten++;
         if (this.perchCooldown > 0) {
            this.perchCooldown--;
         }

         ItemStack stack = this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (stack.get(DataComponents.FOOD) != null) {
            if (this.ticksSinceEaten > 600) {
               ItemStack finishedStack = stack.finishUsingItem(this.level(), this);
               if (!finishedStack.isEmpty()) {
                  this.setItemSlot(EquipmentSlot.MAINHAND, finishedStack);
               }

               this.ticksSinceEaten = 0;
            } else if (this.ticksSinceEaten > 560 && this.random.nextFloat() < 0.1F) {
               this.playSound(NaturalistAnimal.eatingSound(stack), 1.0F, 1.0F);
               this.level().broadcastEntityEvent(this, (byte)45);
            }
         }
      }
   }

   public void handleEntityEvent(byte id) {
      super.handleEntityEvent(id);
      if (id == 45) {
         ItemStack itemStack = this.getItemBySlot(EquipmentSlot.MAINHAND);
         if (!itemStack.isEmpty()) {
            for (int i = 0; i < 8; i++) {
               Vec3 vec3 = new Vec3((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0)
                  .xRot(-this.getXRot() * (float) (Math.PI / 180.0))
                  .yRot(-this.getYRot() * (float) (Math.PI / 180.0));
               this.level()
                  .addParticle(
                     new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(itemStack)),
                     this.getX() + this.getLookAngle().x / 2.0,
                     this.getY(),
                     this.getZ() + this.getLookAngle().z / 2.0,
                     vec3.x,
                     vec3.y + 0.05,
                     vec3.z
                  );
            }
         }
      }
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return NaturalistSoundEvents.VULTURE_AMBIENT.get();
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return NaturalistSoundEvents.VULTURE_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.VULTURE_DEATH.get();
   }

   protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
   }

   static class HighAltitudeFlyingWanderGoal extends FlyingWanderGoal {
      private int preferredAltitude = -1;
      private static final int MIN_ALTITUDE_ABOVE_GROUND = 8;
      private static final int MAX_ALTITUDE_ABOVE_GROUND = 20;
      private static final int ALTITUDE_MARGIN_FROM_BUILD_LIMIT = 32;
      private int wanderAttemptsUntilAltitudeChange = 0;
      private static final int ALTITUDE_CHANGE_INTERVAL_MIN = 16;
      private static final int ALTITUDE_CHANGE_INTERVAL_RANGE = 16;

      public HighAltitudeFlyingWanderGoal(Vulture mob) {
         super(mob);
      }

      @Override
      public Vec3 findPos() {
         Vec3 lookVec = this.mob.getViewVector(0.0F);
         if (this.preferredAltitude >= 0 && this.wanderAttemptsUntilAltitudeChange > 0) {
            this.wanderAttemptsUntilAltitudeChange--;
         } else {
            BlockPos mobPos = this.mob.blockPosition();
            Level level = this.mob.level();
            int groundY = level.getHeight(Types.WORLD_SURFACE, mobPos.getX(), mobPos.getZ());
            int minAltitude = groundY + 8;
            int maxAltitude = Math.min(groundY + 20, level.getMaxY() - 32);
            this.preferredAltitude = Mth.nextInt(this.mob.getRandom(), minAltitude, maxAltitude);
            this.wanderAttemptsUntilAltitudeChange = 16 + this.mob.getRandom().nextInt(16);
         }

         double offsetX = lookVec.x * 8.0 + this.mob.getRandom().nextInt(5) - 2.0;
         double offsetZ = lookVec.z * 8.0 + this.mob.getRandom().nextInt(5) - 2.0;
         return new Vec3(this.mob.getX() + offsetX, this.preferredAltitude, this.mob.getZ() + offsetZ);
      }
   }

   static class VultureAttackGoal extends MeleeAttackGoal {
      public VultureAttackGoal(@NotNull PathfinderMob mob, double speedModifier, boolean followingTargetEvenIfNotSeen) {
         super(mob, speedModifier, followingTargetEvenIfNotSeen);
      }

      public boolean canUse() {
         return !(this.mob.getTarget() instanceof Player player && (player.getHealth() > 6.0F || player.getMainHandItem().isEmpty()))
            ? this.mob.getMainHandItem().isEmpty() && super.canUse()
            : false;
      }

      public boolean canContinueToUse() {
         return !(this.mob.getTarget() instanceof Player player && (player.getHealth() > 6.0F || player.getMainHandItem().isEmpty()))
            ? this.mob.getMainHandItem().isEmpty() && super.canContinueToUse()
            : false;
      }

      protected void checkAndPerformAttack(@NotNull LivingEntity enemy) {
         if (this.mob.isWithinMeleeAttackRange(enemy) && this.isTimeToAttack()) {
            this.resetAttackCooldown();
            this.mob.swing(InteractionHand.MAIN_HAND);
            if (!(enemy instanceof Player)) {
               this.mob.doHurtTarget(getServerLevel(this.mob), enemy);
            }

            if (enemy instanceof Player && this.mob.getMainHandItem().isEmpty() && !enemy.getMainHandItem().isEmpty()) {
               this.mob.setItemSlot(EquipmentSlot.MAINHAND, enemy.getMainHandItem().split(1));
               Level level = this.mob.level();
               level.playSound(
                  null,
                  this.mob.getX(),
                  this.mob.getY(),
                  this.mob.getZ(),
                  SoundEvents.ITEM_PICKUP,
                  SoundSource.NEUTRAL,
                  0.2F,
                  ((level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
               );
               this.mob.setTarget(null);
               this.mob.setAggressive(false);
            }
         }
      }
   }

   static class VultureFleePlayerGoal extends Goal {
      private final Vulture vulture;
      private final double speedModifier;
      private final float detectRange;
      private final TargetingConditions fleeConditions;
      @Nullable
      private Player toAvoid;
      private int recalcTimer;
      private static final int RECALC_INTERVAL = 20;

      public VultureFleePlayerGoal(@NotNull Vulture vulture, float detectRange, double speedModifier) {
         this.vulture = vulture;
         this.detectRange = detectRange;
         this.speedModifier = speedModifier;
         this.fleeConditions = TargetingConditions.forNonCombat()
            .range(detectRange)
            .selector((entity, level) -> EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity));
         this.setFlags(EnumSet.of(Flag.MOVE));
      }

      public boolean canUse() {
         if (this.vulture.getTarget() != null) {
            return false;
         }

         this.toAvoid = getServerLevel(this.vulture).getNearestPlayer(this.fleeConditions, this.vulture);
         return this.toAvoid != null;
      }

      public boolean canContinueToUse() {
         return this.toAvoid != null && this.toAvoid.isAlive() && this.vulture.distanceToSqr(this.toAvoid) < this.detectRange * this.detectRange;
      }

      public void start() {
         this.vulture.startle(Objects.requireNonNull(this.toAvoid).position());
         this.recalcTimer = 20;
         this.fleeAway();
      }

      public void tick() {
         if (--this.recalcTimer <= 0) {
            this.recalcTimer = 20;
            this.fleeAway();
         }
      }

      public void stop() {
         this.toAvoid = null;
      }

      private void fleeAway() {
         Vec3 fleeTo = DefaultRandomPos.getPosAway(this.vulture, 16, 7, Objects.requireNonNull(this.toAvoid).position());
         if (fleeTo == null
            || !(this.toAvoid.distanceToSqr(fleeTo) >= this.toAvoid.distanceToSqr(this.vulture))
            || !this.vulture.getNavigation().moveTo(fleeTo.x, fleeTo.y, fleeTo.z, this.speedModifier)) {
            Vec3 away = new Vec3(this.vulture.getX() - this.toAvoid.getX(), 0.0, this.vulture.getZ() - this.toAvoid.getZ());
            away = away.lengthSqr() < 1.0E-4 ? this.vulture.getViewVector(1.0F) : away.normalize();
            this.vulture
               .getMoveControl()
               .setWantedPosition(this.vulture.getX() + away.x * 12.0, this.vulture.getY() + 8.0, this.vulture.getZ() + away.z * 12.0, this.speedModifier);
         }
      }
   }

   static class VulturePathNavigation extends FlyingPathNavigation {
      public VulturePathNavigation(@NotNull Mob mob, Level level) {
         super(mob, level);
      }

      public boolean isStableDestination(@NotNull BlockPos pos) {
         return super.isStableDestination(pos) && this.mob.level().getBlockState(pos).is(NaturalistBlockTags.VULTURE_PERCH_BLOCKS);
      }
   }

   static class VulturePerchOnCactusGoal extends MoveToBlockGoal {
      private final Vulture vulture;
      private final int horizontalRange;
      private final int verticalRange;
      private int perchTime;
      private static final int MAX_PERCH_TIME = 300;
      private static final int MAX_INITIAL_DELAY = 1200;
      private static final double SNAP_DISTANCE_SQR = 0.04;
      private final Set<BlockPos> reservedByOthers = new HashSet<>();

      public VulturePerchOnCactusGoal(@NotNull Vulture vulture, double speedModifier, int searchRange, int verticalSearchRange) {
         super(vulture, speedModifier, searchRange, verticalSearchRange);
         this.vulture = vulture;
         this.horizontalRange = searchRange;
         this.verticalRange = verticalSearchRange;
         this.nextStartTick = vulture.getRandom().nextInt(1200);
      }

      protected boolean isValidTarget(@NotNull LevelReader level, @NotNull BlockPos pos) {
         return this.reservedByOthers.contains(pos) ? false : level.getBlockState(pos).is(Blocks.CACTUS) && level.getBlockState(pos.above()).isAir();
      }

      public boolean canUse() {
         if (this.vulture.getTarget() == null && this.vulture.canPerch() && !Vulture.FOOD_ITEMS.test(this.vulture.getMainHandItem())) {
            if (this.nextStartTick <= 0) {
               this.refreshReservations();
            }

            return super.canUse();
         } else {
            return false;
         }
      }

      public boolean canContinueToUse() {
         return this.perchTime < 300 && this.vulture.getTarget() == null && this.vulture.canPerch() && super.canContinueToUse();
      }

      public void start() {
         super.start();
         this.perchTime = 0;
         this.vulture.setPerchTarget(this.blockPos.immutable());
      }

      public void stop() {
         super.stop();
         this.perchTime = 0;
         this.vulture.setPerchTarget(null);
         this.vulture.setPerched(false);
      }

      public void tick() {
         super.tick();
         boolean reached = this.isReachedTarget();
         this.vulture.setPerched(reached);
         if (reached) {
            Vec3 perch = new Vec3(this.blockPos.getX() + 0.5, this.blockPos.getY() + 1, this.blockPos.getZ() + 0.5);
            Vec3 offset = perch.subtract(this.vulture.position());
            this.vulture.getNavigation().stop();
            if (offset.lengthSqr() > 0.04) {
               this.vulture.setDeltaMovement(offset.scale(0.25));
            } else {
               this.vulture.setPos(perch.x, perch.y, perch.z);
               this.vulture.setDeltaMovement(Vec3.ZERO);
            }

            this.perchTime++;
         }
      }

      private void refreshReservations() {
         this.reservedByOthers.clear();

         for (Vulture other : this.vulture
            .level()
            .getEntitiesOfClass(
               Vulture.class,
               this.vulture.getBoundingBox().inflate(this.horizontalRange * 2.0, this.verticalRange * 2.0, this.horizontalRange * 2.0),
               otherx -> otherx != this.vulture && otherx.getPerchTarget() != null
            )) {
            this.reservedByOthers.add(other.getPerchTarget());
         }
      }
   }

   static class VultureSearchForFoodGoal extends Goal {
      private final Vulture mob;
      private final double speedModifier;
      private final double horizontalSearchRange;
      private final double verticalSearchRange;
      private final Ingredient ingredient;

      public VultureSearchForFoodGoal(Vulture mob, double speedModifier, Ingredient ingredient, double horizontalSearchRange, double verticalSearchRange) {
         this.setFlags(EnumSet.of(Flag.MOVE));
         this.mob = mob;
         this.speedModifier = speedModifier;
         this.ingredient = ingredient;
         this.horizontalSearchRange = horizontalSearchRange;
         this.verticalSearchRange = verticalSearchRange;
      }

      public boolean canUse() {
         if (Vulture.FOOD_ITEMS.test(this.mob.getMainHandItem())) {
            return false;
         }

         List<ItemEntity> list = this.mob
            .level()
            .getEntitiesOfClass(
               ItemEntity.class,
               this.mob.getBoundingBox().inflate(this.horizontalSearchRange, this.verticalSearchRange, this.horizontalSearchRange),
               itemEntity -> this.ingredient.test(itemEntity.getItem())
            );
         return !list.isEmpty() && !Vulture.FOOD_ITEMS.test(this.mob.getMainHandItem());
      }

      public void tick() {
         List<ItemEntity> list = this.mob
            .level()
            .getEntitiesOfClass(
               ItemEntity.class,
               this.mob.getBoundingBox().inflate(this.horizontalSearchRange, this.verticalSearchRange, this.horizontalSearchRange),
               itemEntity -> this.ingredient.test(itemEntity.getItem())
            );
         if (!Vulture.FOOD_ITEMS.test(this.mob.getMainHandItem()) && !list.isEmpty()) {
            this.mob.getNavigation().moveTo((Entity)list.getFirst(), this.speedModifier);
         }
      }

      public void start() {
         List<ItemEntity> list = this.mob
            .level()
            .getEntitiesOfClass(
               ItemEntity.class,
               this.mob.getBoundingBox().inflate(this.horizontalSearchRange, this.verticalSearchRange, this.horizontalSearchRange),
               itemEntity -> this.ingredient.test(itemEntity.getItem())
            );
         if (!list.isEmpty()) {
            this.mob.getNavigation().moveTo((Entity)list.getFirst(), this.speedModifier);
         }
      }
   }
}
