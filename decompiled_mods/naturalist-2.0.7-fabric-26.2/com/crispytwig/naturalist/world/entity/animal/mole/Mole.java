package com.crispytwig.naturalist.world.entity.animal.mole;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistEntityTypes;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.world.entity.AnimationSoundPlayer;
import com.crispytwig.naturalist.world.entity.AnimationSoundTrack;
import com.crispytwig.naturalist.world.entity.HidingAnimal;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.ai.goal.HideGoal;
import com.crispytwig.naturalist.world.entity.animal.NaturalistAnimal;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.AgeableMob.AgeableMobGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class Mole extends NaturalistAnimal implements HidingAnimal, DataDrivenVariantAnimal {
   private static final int STATE_UNROLLED = 0;
   private static final int STATE_DIGGING = 1;
   private static final int STATE_UNDERGROUND = 2;
   private static final int STATE_PEEKING = 3;
   private static final int STATE_UNROLLING = 4;
   private static final int DIG_DOWN_TIME = 20;
   private static final int MOUND_SPAWN_TIME = 13;
   private static final int PEEK_TIME = 44;
   private static final int UNROLL_TIME = 25;
   private static final int CALM_TIME = 60;
   private static final int ATTACKER_MEMORY_TIME = 1200;
   private static final int DIG_LOCKOUT_TIME = 60;
   private static final int DIG_HOLD_TIME = 3;
   private static final int UNDERGROUND_GRACE = 60;
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Mole.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> DATA_STATE = SynchedEntityData.defineId(Mole.class, EntityDataSerializers.INT);
   private int stateTicks;
   private int calmTicks;
   private int peekTicks;
   private boolean threatDetected;
   private boolean peekSawThreat;
   @Nullable
   private UUID rememberedAttacker;
   private int attackerMemoryTicks;
   private int digLockoutTicks;
   private int dugOutHoldTicks;
   private int undergroundGraceTicks;
   @Nullable
   private BlockPos lastMoundPos;
   private int clientStateTicks;
   private int lastClientState = -1;
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState walkAnimationState = new SmoothAnimationState();
   public final SmoothAnimationState digDownAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState undergroundAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState spawnAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState peekAnimationState = SmoothAnimationState.pose();
   public final SmoothAnimationState digUpAnimationState = SmoothAnimationState.pose();
   private static final int DIRT_PUFF_PARTICLES = 16;
   private static final AnimationSoundTrack WALK_SOUNDS = AnimationSoundTrack.builder(1.0F, true)
      .at(0.13F, NaturalistSoundEvents.MOLE_STEP, 0.15F, 1.0F)
      .at(0.21F, NaturalistSoundEvents.MOLE_STEP, 0.25F, 1.0F)
      .at(0.63F, NaturalistSoundEvents.MOLE_STEP, 0.15F, 1.0F)
      .at(0.71F, NaturalistSoundEvents.MOLE_STEP, 0.25F, 1.0F)
      .build();
   private static final AnimationSoundTrack DIG_DOWN_SOUNDS = AnimationSoundTrack.builder(1.0F, false)
      .at(0.0F, NaturalistSoundEvents.MOLE_DIG_DOWN, 0.7F, 1.0F)
      .build();
   private static final AnimationSoundTrack DIG_UP_SOUNDS = AnimationSoundTrack.builder(1.0F, false)
      .at(0.0F, NaturalistSoundEvents.MOLE_DIG_UP, 0.7F, 1.0F)
      .build();
   private static final AnimationSoundTrack PEEK_SOUNDS = AnimationSoundTrack.builder(2.1667F, false)
      .at(0.0F, NaturalistSoundEvents.MOLE_PEEK, 0.7F, 1.0F)
      .build();
   private final AnimationSoundPlayer animationSounds = new AnimationSoundPlayer()
      .add(this.walkAnimationState, WALK_SOUNDS)
      .add(this.digDownAnimationState, DIG_DOWN_SOUNDS)
      .add(this.digUpAnimationState, DIG_UP_SOUNDS)
      .add(this.peekAnimationState, PEEK_SOUNDS);

   public Mole(EntityType<? extends NaturalistAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.2);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, this.getDefaultVariant().identifier().toString());
      builder.define(DATA_STATE, 0);
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/mole.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   private int getState() {
      return (Integer)this.entityData.get(DATA_STATE);
   }

   private void setState(int state) {
      this.entityData.set(DATA_STATE, state);
      this.applyStateEffects(state);
      if (state == 1 || state == 0) {
         this.gameEvent(GameEvent.ENTITY_ACTION);
      }

      if (state == 2) {
         this.placeTrailMound();
      }

      if (state == 1 || state == 3 || state == 4) {
         BlockPos pos = this.blockPosition();
         this.setPos(pos.getX() + 0.5, this.getY(), pos.getZ() + 0.5);
         this.getNavigation().stop();
      }
   }

   private void applyStateEffects(int state) {
      switch (state) {
         case 1:
            this.stateTicks = 20;
            break;
         case 2:
            this.calmTicks = 0;
            this.peekTicks = 100 + this.random.nextInt(300);
            this.lastMoundPos = null;
            this.undergroundGraceTicks = 60;
            break;
         case 3:
            this.stateTicks = 57;
            this.peekSawThreat = false;
            break;
         case 4:
            this.stateTicks = 25;
      }

      AttributeInstance stepHeight = this.getAttribute(Attributes.STEP_HEIGHT);
      if (stepHeight != null) {
         stepHeight.setBaseValue(state == 0 ? 0.6 : 1.0);
      }
   }

   public boolean isUnrolled() {
      return this.getState() == 0;
   }

   public boolean isRolledUp() {
      return !this.isUnrolled();
   }

   @Override
   public boolean canHide() {
      int state = this.getState();
      return state == 1 || state == 3 || state == 4;
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putInt("MoleState", this.getState());
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      int state = input.getIntOr("MoleState", 0);
      this.entityData.set(DATA_STATE, state);
      this.applyStateEffects(state);
   }

   public boolean isFood(@NotNull ItemStack stack) {
      return stack.is(Items.SPIDER_EYE);
   }

   @Nullable
   public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob mob) {
      Mole baby = (Mole)NaturalistEntityTypes.MOLE.get().create(level, EntitySpawnReason.BREEDING);
      if (baby != null) {
         baby.setVariantString(this.getOffspringVariantId(mob, this.random));
      }

      return baby;
   }

   public @NonNull SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason spawnType, @Nullable SpawnGroupData spawnGroupData
   ) {
      this.selectVariantForSpawn(level);
      if (spawnGroupData == null) {
         spawnGroupData = new AgeableMobGroupData(0.05F);
      }

      return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new HideGoal(this));
      this.goalSelector.addGoal(1, new Mole.MolePanicGoal(this, 2.0));
      this.goalSelector.addGoal(2, new Mole.MoleFleeGoal(this));
      this.goalSelector.addGoal(3, new Mole.MoleScurryGoal(this));
      this.goalSelector.addGoal(3, new BreedGoal(this, 1.0) {
         public boolean canUse() {
            return Mole.this.isUnrolled() && super.canUse();
         }

         public boolean canContinueToUse() {
            return Mole.this.isUnrolled() && super.canContinueToUse();
         }
      });
      this.goalSelector.addGoal(4, new TemptGoal(this, 1.25, stack -> stack.is(Items.SPIDER_EYE), false) {
         public boolean canUse() {
            return Mole.this.isUnrolled() && super.canUse();
         }
      });
      this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.25) {
         public boolean canUse() {
            return Mole.this.isUnrolled() && super.canUse();
         }
      });
      this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 1.0));
      this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F, 0.02F) {
         public boolean canUse() {
            return Mole.this.isUnrolled() && super.canUse();
         }
      });
      this.goalSelector.addGoal(8, new RandomLookAroundGoal(this) {
         public boolean canUse() {
            return Mole.this.isUnrolled() && super.canUse();
         }
      });
   }

   protected void customServerAiStep(@NotNull ServerLevel level) {
      super.customServerAiStep(level);
      if (this.attackerMemoryTicks > 0) {
         this.attackerMemoryTicks--;
      }

      if (this.digLockoutTicks > 0) {
         this.digLockoutTicks--;
      }

      if (this.undergroundGraceTicks > 0) {
         this.undergroundGraceTicks--;
      }

      if (this.dugOutHoldTicks > 0) {
         this.dugOutHoldTicks--;
         freezeInPlace(this);
      } else {
         if (this.tickCount % 4 == 0) {
            this.threatDetected = this.scanForThreats();
         }

         int state = this.getState();
         if (state == 0) {
            if (this.threatDetected) {
               this.tryRollUp();
            }
         } else {
            boolean forcedOut = this.isOnFire() || this.isInWater() || this.isLeashed() || this.isPassenger();
            if (forcedOut && state != 4) {
               this.setState(4);
            } else {
               switch (state) {
                  case 1:
                     if (--this.stateTicks <= 0) {
                        this.setState(2);
                     }
                     break;
                  case 2:
                     if (this.threatDetected) {
                        this.calmTicks = 0;
                        if (--this.peekTicks <= 0) {
                           this.setState(3);
                        }
                     } else if (++this.calmTicks >= 60) {
                        this.setState(3);
                     }

                     this.leaveDirtTrail();
                     break;
                  case 3:
                     if (this.threatDetected) {
                        this.peekSawThreat = true;
                     }

                     if (--this.stateTicks <= 0) {
                        this.setState(this.peekSawThreat ? 1 : 4);
                     }
                     break;
                  case 4:
                     if (!forcedOut && this.threatDetected && this.digLockoutTicks <= 0) {
                        this.setState(2);
                     } else if (--this.stateTicks <= 0) {
                        this.setState(0);
                     }
               }
            }
         }
      }
   }

   private boolean scanForThreats() {
      return !this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(7.0, 2.0, 7.0), this::isThreat).isEmpty();
   }

   private boolean isThreat(LivingEntity entity) {
      if (!entity.isAlive() || entity.isSpectator()) {
         return false;
      } else if (entity.is(EntityTypeTags.UNDEAD)) {
         return true;
      } else {
         return this.attackerMemoryTicks > 0 && entity.getUUID().equals(this.rememberedAttacker)
            ? true
            : entity instanceof Player player && (player.isSprinting() || player.isPassenger());
      }
   }

   private void tryRollUp() {
      if (this.digLockoutTicks <= 0
         && this.getState() == 0
         && this.onGround()
         && !this.isOnFire()
         && !this.isFreezing()
         && !this.isInWater()
         && !this.isLeashed()
         && !this.isPassenger()) {
         this.setState(1);
      }
   }

   public void holdForDigging() {
      this.dugOutHoldTicks = 3;
   }

   public boolean isBeingDugOut() {
      return this.dugOutHoldTicks <= 0;
   }

   public boolean canBeDugOut() {
      return this.getState() == 2 && this.undergroundGraceTicks <= 0;
   }

   public void popOut(LivingEntity digger) {
      this.rememberedAttacker = digger.getUUID();
      this.attackerMemoryTicks = 1200;
      this.digLockoutTicks = 60;
      this.dugOutHoldTicks = 0;
      int state = this.getState();
      if (state != 4 && state != 0) {
         this.setState(4);
      }
   }

   private void leaveDirtTrail() {
      if (!(this.getDeltaMovement().horizontalDistanceSqr() < 1.0E-4)) {
         this.placeTrailMound();
      }
   }

   private void placeTrailMound() {
      if (this.onGround()) {
         BlockPos pos = this.blockPosition();
         if (!pos.equals(this.lastMoundPos)) {
            this.lastMoundPos = pos;
            BlockPos below = pos.below();
            if (this.level().getBlockState(below).isFaceSturdy(this.level(), below, Direction.UP)
               && this.level().getBlockState(pos).getCollisionShape(this.level(), pos).isEmpty()) {
               if (this.level().getEntitiesOfClass(DirtTrail.class, new AABB(pos)).isEmpty()) {
                  DirtTrail trail = (DirtTrail)NaturalistEntityTypes.DIRT_TRAIL.get().create(this.level(), EntitySpawnReason.TRIGGERED);
                  if (trail != null) {
                     trail.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
                     trail.setSmall(this.isBaby());
                     this.level().addFreshEntity(trail);
                  }
               }
            }
         }
      }
   }

   public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
      boolean peeking = this.getState() == 3;
      if (this.isRolledUp() && !peeking && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return false;
      }

      boolean hurt = super.hurtServer(level, source, amount);
      if (hurt && source.getEntity() instanceof LivingEntity attacker) {
         if (peeking) {
            this.popOut(attacker);
         } else {
            this.rememberedAttacker = attacker.getUUID();
            this.attackerMemoryTicks = 1200;
            this.tryRollUp();
         }
      }

      return hurt;
   }

   public boolean isPushable() {
      return !this.isRolledUp() && super.isPushable();
   }

   public void jumpFromGround() {
      if (!this.isRolledUp()) {
         super.jumpFromGround();
      }
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      if (this.isRolledUp()) {
         return InteractionResult.PASS;
      }

      ItemStack stack = player.getItemInHand(hand);
      if (this.isFood(stack) && this.getHealth() < this.getMaxHealth()) {
         if (!this.level().isClientSide()) {
            this.usePlayerItem(player, hand, stack);
            this.heal(2.0F);
            this.playSound(NaturalistAnimal.eatingSound(stack), 1.0F, 1.0F);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   @Nullable
   protected SoundEvent getAmbientSound() {
      return this.isRolledUp() ? null : NaturalistSoundEvents.MOLE_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(@NotNull DamageSource source) {
      return NaturalistSoundEvents.MOLE_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.MOLE_DEATH.get();
   }

   protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
         this.animationSounds.tick(this);
      }
   }

   private void setupAnimationStates() {
      int state = this.getState();
      if (state != this.lastClientState) {
         this.lastClientState = state;
         this.clientStateTicks = 0;
         if (state == 1 || state == 4) {
            this.spawnDirtPuff();
         }
      } else {
         this.clientStateTicks++;
      }

      boolean unrolled = state == 0;
      boolean moving = NaturalistAnimal.isVisiblyMoving(this);
      boolean peeking = state == 3;
      this.digDownAnimationState.animateWhen(state == 1, this.tickCount);
      this.undergroundAnimationState.animateWhen(state == 2, this.tickCount);
      this.spawnAnimationState.animateWhen(peeking && this.clientStateTicks < 13, this.tickCount);
      this.peekAnimationState.animateWhen(peeking && this.clientStateTicks >= 13, this.tickCount);
      this.digUpAnimationState.animateWhen(state == 4, this.tickCount);
      this.walkAnimationState.animateWhen(unrolled && moving, this.tickCount);
      this.idleAnimationState.animateWhen(unrolled && !moving, this.tickCount);
   }

   private void spawnDirtPuff() {
      BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState());

      for (int i = 0; i < 16; i++) {
         this.level()
            .addParticle(
               particle,
               this.getRandomX(0.75),
               this.getY() + 0.1,
               this.getRandomZ(0.75),
               this.random.nextGaussian() * 0.05,
               0.1 + this.random.nextFloat() * 0.15,
               this.random.nextGaussian() * 0.05
            );
      }
   }

   private static class MoleFleeGoal extends AvoidEntityGoal<LivingEntity> {
      private final Mole mole;

      public MoleFleeGoal(Mole mole) {
         super(
            mole,
            LivingEntity.class,
            entity -> !(entity instanceof Mole) && (entity instanceof Player || entity instanceof Mob),
            6.0F,
            1.0,
            1.5,
            entity -> true
         );
         this.mole = mole;
      }

      public boolean canUse() {
         return this.mole.isBeingDugOut() && this.mole.getState() == 2 && super.canUse();
      }

      public boolean canContinueToUse() {
         return this.mole.isBeingDugOut() && this.mole.getState() == 2 && super.canContinueToUse();
      }
   }

   private static class MolePanicGoal extends PanicGoal {
      public MolePanicGoal(Mole mole, double speedModifier) {
         super(mole, speedModifier);
      }

      protected boolean shouldPanic() {
         return this.mob.isOnFire() || this.mob.isFreezing();
      }
   }

   private static class MoleScurryGoal extends RandomStrollGoal {
      private final Mole mole;

      public MoleScurryGoal(Mole mole) {
         super(mole, 1.5, 1);
         this.mole = mole;
      }

      public boolean canUse() {
         return this.mole.isBeingDugOut() && this.mole.getState() == 2 && super.canUse();
      }

      public boolean canContinueToUse() {
         return this.mole.isBeingDugOut() && this.mole.getState() == 2 && super.canContinueToUse();
      }

      @Nullable
      protected Vec3 getPosition() {
         return DefaultRandomPos.getPos(this.mob, 5, 4);
      }
   }
}
