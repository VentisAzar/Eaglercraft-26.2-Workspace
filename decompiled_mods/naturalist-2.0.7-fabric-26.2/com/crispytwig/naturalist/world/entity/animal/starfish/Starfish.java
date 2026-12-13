package com.crispytwig.naturalist.world.entity.animal.starfish;

import com.crispytwig.naturalist.Naturalist;
import com.crispytwig.naturalist.registry.NaturalistMobVariants;
import com.crispytwig.naturalist.registry.NaturalistRegistry;
import com.crispytwig.naturalist.world.entity.SmoothAnimationState;
import com.crispytwig.naturalist.world.entity.VariantBucketable;
import com.crispytwig.naturalist.world.entity.variant.MobVariant;
import com.crispytwig.naturalist.world.level.block.StarfishBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Starfish extends WaterAnimal implements VariantBucketable {
   public static final String[] VARIANT_NAMES = new String[]{"orange", "purple", "blue", "red"};
   private static final ResourceKey<MobVariant> DEFAULT_VARIANT = NaturalistMobVariants.createKey(NaturalistMobVariants.registryFor("starfish"), "orange");
   private static final EntityDataAccessor<String> DATA_VARIANT = SynchedEntityData.defineId(Starfish.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(Starfish.class, EntityDataSerializers.BOOLEAN);
   public final SmoothAnimationState idleAnimationState = new SmoothAnimationState();

   public Starfish(EntityType<? extends WaterAnimal> entityType, Level level) {
      super(entityType, level);
   }

   public static Builder createAttributes() {
      return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.0);
   }

   protected void defineSynchedData(@NotNull Builder builder) {
      super.defineSynchedData(builder);
      builder.define(DATA_VARIANT, DEFAULT_VARIANT.identifier().toString());
      builder.define(FROM_BUCKET, false);
   }

   @Override
   public ResourceKey<MobVariant> getDefaultVariant() {
      return DEFAULT_VARIANT;
   }

   @Override
   public String[] getLegacyVariantNames() {
      return VARIANT_NAMES;
   }

   @Override
   public Identifier getFallbackVariantTexture() {
      return Naturalist.location("textures/entity/starfish/orange.png");
   }

   @Override
   public String getVariantString() {
      return (String)this.entityData.get(DATA_VARIANT);
   }

   @Override
   public void setVariantString(String location) {
      this.entityData.set(DATA_VARIANT, location);
   }

   public boolean fromBucket() {
      return (Boolean)this.entityData.get(FROM_BUCKET);
   }

   public void setFromBucket(boolean fromBucket) {
      this.entityData.set(FROM_BUCKET, fromBucket);
   }

   public boolean requiresCustomPersistence() {
      return super.requiresCustomPersistence() || this.fromBucket();
   }

   public boolean removeWhenFarAway(double distance) {
      return distance > 16384.0 && !this.fromBucket() && !this.hasCustomName();
   }

   public void addAdditionalSaveData(@NotNull ValueOutput output) {
      super.addAdditionalSaveData(output);
      this.saveVariant(output);
      output.putBoolean("FromBucket", this.fromBucket());
   }

   public void readAdditionalSaveData(@NotNull ValueInput input) {
      super.readAdditionalSaveData(input);
      this.loadVariant(input);
      this.setFromBucket(input.getBooleanOr("FromBucket", false));
   }

   @NotNull
   public ItemStack getBucketItemStack() {
      return new ItemStack((ItemLike)NaturalistRegistry.STARFISH_BUCKET.get());
   }

   @NotNull
   public SoundEvent getPickupSound() {
      return SoundEvents.BUCKET_FILL_FISH;
   }

   public static boolean checkStarfishSpawnRules(
      EntityType<? extends Starfish> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random
   ) {
      return pos.getY() < level.getLevel().getSeaLevel()
         && level.getFluidState(pos).is(FluidTags.WATER)
         && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
   }

   @Nullable
   public SpawnGroupData finalizeSpawn(
      @NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull EntitySpawnReason reason, @Nullable SpawnGroupData spawnData
   ) {
      if (reason != EntitySpawnReason.BUCKET) {
         this.selectVariantForSpawn(level);
      }

      return super.finalizeSpawn(level, difficulty, reason, spawnData);
   }

   public boolean isPushable() {
      return false;
   }

   @NotNull
   public InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
      return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
   }

   private ItemLike getPlaceableBlock() {
      return switch (this.getLegacyVariantIndex()) {
         case 1 -> (StarfishBlock)NaturalistRegistry.PURPLE_STARFISH.get();
         case 2 -> (StarfishBlock)NaturalistRegistry.BLUE_STARFISH.get();
         case 3 -> (StarfishBlock)NaturalistRegistry.RED_STARFISH.get();
         default -> (StarfishBlock)NaturalistRegistry.ORANGE_STARFISH.get();
      };
   }

   protected void dropCustomDeathLoot(@NotNull ServerLevel level, @NotNull DamageSource source, boolean hitByPlayer) {
      super.dropCustomDeathLoot(level, source, hitByPlayer);
      this.spawnAtLocation(level, this.getPlaceableBlock());
   }

   public void tick() {
      super.tick();
      if (this.level().isClientSide()) {
         this.setupAnimationStates();
      }
   }

   private void setupAnimationStates() {
      this.idleAnimationState.animateWhen(true, this.tickCount);
   }

   public boolean canUsePortal(boolean allowPassengers) {
      return false;
   }
}
