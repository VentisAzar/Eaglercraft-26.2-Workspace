package com.crispytwig.naturalist.world.entity.animal.dragonfly;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistMobVariants;
import com.crispytwig.naturalist.registry.NaturalistSoundEvents;
import com.crispytwig.naturalist.tags.NaturalistBlockTags;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.variant.DataDrivenVariantAnimal;
import com.crispytwig.naturalist.world.entity.variant.MobVariant;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.MovementEmission;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Dragonfly extends PathfinderMob implements DataDrivenVariantAnimal {
   public static final String[] VARIANT_NAMES = new String[]{"blue", "green", "red"};
   private static final String DEFAULT_VARIANT_ID = "naturalist:blue";
   private static final EntityDataAccessor<String> VARIANT_ID = SynchedEntityData.defineId(Dragonfly.class, EntityDataSerializers.STRING);
   @Nullable
   private BlockPos targetPosition;
   private int hoverTicks;
   public final SmoothAnimationState flyAnimationState = new SmoothAnimationState();

   public Dragonfly(@NotNull EntityType<? extends PathfinderMob> entityType, Level level) {
      super(entityType, level);
      this.setHoverTicks(30);
      this.setNoGravity(true);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(VARIANT_ID, "naturalist:blue");
   }

   @Override
   public ResourceKey<MobVariant> getDefaultVariant() {
      return NaturalistMobVariants.createKey(NaturalistMobVariants.registryFor("dragonfly"), "blue");
   }

   @Override
   public String[] getLegacyVariantNames() {
      return VARIANT_NAMES;
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/dragonfly/blue_dragonfly.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(VARIANT_ID);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(VARIANT_ID, location);
   }

   public int getHoverTicks() {
      return this.hoverTicks;
   }

   public void setHoverTicks(int hoverTicks) {
      this.hoverTicks = hoverTicks;
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
   }

   public static boolean checkDragonflySpawnRules(
      EntityType<? extends Dragonfly> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random
   ) {
      return level.getBlockState(pos.below()).is(NaturalistBlockTags.DRAGONFLIES_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8;
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData spawnData) {
      this.selectVariantForSpawn(level);
      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(@NotNull Entity entity) {
   }

   protected void pushEntities() {
   }

   public boolean causeFallDamage(double fallDistance, float multiplier, @NotNull DamageSource source) {
      return false;
   }

   protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
   }

   protected @NotNull MovementEmission getMovementEmission() {
      return MovementEmission.EVENTS;
   }

   protected void doWaterSplashEffect() {
   }

   public float getWalkTargetValue(@NotNull BlockPos blockPos) {
      return this.level().getBlockState(blockPos).isAir() && this.level().isWaterAt(blockPos.below(2)) ? 10.0F : 0.0F;
   }

   public boolean isInvertedHealAndHarm() {
      return true;
   }

   @NotNull
   protected InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (stack.is(Items.CHORUS_FRUIT)) {
         this.playSound((SoundEvent)SoundEvents.GENERIC_EAT.value());
         if (!player.getAbilities().instabuild) {
            stack.shrink(1);
         }

         if (!this.level().isClientSide()) {
            AreaEffectCloud areaEffectCloud = new AreaEffectCloud(this.level(), this.getX(), this.getY(), this.getZ());
            areaEffectCloud.setOwner(this);
            areaEffectCloud.setCustomParticle(PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F));
            areaEffectCloud.setRadius(0.5F);
            areaEffectCloud.setDuration(200);
            areaEffectCloud.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1));
            areaEffectCloud.setPos(this.getX(), this.getY(), this.getZ());
            this.level().addFreshEntity(areaEffectCloud);
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public void tick() {
      super.tick();
      this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.6, 1.0));
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   protected void customServerAiStep(@NotNull ServerLevel level) {
      super.customServerAiStep(level);
      if (this.targetPosition != null && (!this.level().isEmptyBlock(this.targetPosition) || this.targetPosition.getY() <= this.level().getMinY())) {
         this.targetPosition = null;
      }

      if (this.getHoverTicks() > 0) {
         this.setHoverTicks(Math.max(0, this.getHoverTicks() - 1));
      } else if (this.targetPosition == null || this.targetPosition.closerToCenterThan(this.position(), 2.0)) {
         Vec3 randomPos = RandomPos.generateRandomPos(
            this,
            () -> new BlockPos(
               (int)(this.getX() + this.random.nextInt(7) - this.random.nextInt(7)),
               (int)(this.getY() + this.random.nextInt(6) - 2.0),
               (int)(this.getZ() + this.random.nextInt(7) - this.random.nextInt(7))
            )
         );
         assert randomPos != null;
         this.targetPosition = new BlockPos(new Vec3i((int)randomPos.x, (int)randomPos.y, (int)randomPos.z));
         this.setHoverTicks(15);
      }

      if (this.targetPosition != null && this.getHoverTicks() <= 0) {
         Vec3 vec32 = this.getVec3();
         this.setDeltaMovement(vec32);
         this.zza = 5.0F;
         float h = Mth.wrapDegrees((float)(Mth.atan2(vec32.z, vec32.x) * 180.0F / (float)Math.PI) - 90.0F - this.getYRot());
         this.setYRot(this.getYRot() + h);
      }
   }

   @NotNull
   private Vec3 getVec3() {
      assert this.targetPosition != null;
      double x = this.targetPosition.getX() + 0.5 - this.getX();
      assert this.targetPosition != null;
      double y = this.targetPosition.getY() + 0.1 - this.getY();
      assert this.targetPosition != null;
      double z = this.targetPosition.getZ() + 0.5 - this.getZ();
      Vec3 vec3 = this.getDeltaMovement();
      return vec3.add((Math.signum(x) * 0.5 - vec3.x) * 0.1F, (Math.signum(y) * 0.7F - vec3.y) * 0.1F, (Math.signum(z) * 0.5 - vec3.z) * 0.1F);
   }

   protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
   }

   @Nullable
   protected SoundEvent getHurtSound(@NotNull DamageSource damageSource) {
      return NaturalistSoundEvents.DRAGONFLY_HURT.get();
   }

   @Nullable
   protected SoundEvent getDeathSound() {
      return NaturalistSoundEvents.DRAGONFLY_DEATH.get();
   }

   private void setupAnimationStates() {
      this.flyAnimationState.animateWhen(true, this.tickCount);
   }
}
