package com.frikinjay.letmedespawn.mixin;

import com.frikinjay.letmedespawn.Constants;
import com.frikinjay.letmedespawn.util.DespawnTracked;
import com.frikinjay.letmedespawn.util.DespawnUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Mob.class, priority = 1010)
public abstract class MobMixin extends LivingEntity implements DespawnTracked {
   @Unique
   private static final String letmedespawn$SPAWNER_KEY = "letmedespawn_spawner";
   @Unique
   private static final String letmedespawn$TRIAL_SPAWNER_KEY = "letmedespawn_trial_spawner";
   @Unique
   private static final String letmedespawn$TRIAL_SPAWNER_POS_KEY = "letmedespawn_trial_spawner_pos";
   @Unique
   private static final String letmedespawn$TRIAL_RELEASED_KEY = "letmedespawn_trial_released";
   @Unique
   private boolean letmedespawn$spawnedBySpawner;
   @Unique
   private boolean letmedespawn$spawnedByTrialSpawner;
   @Unique
   private BlockPos letmedespawn$trialSpawnerPos;
   @Unique
   private boolean letmedespawn$releasedByTrialSpawner;
   @Unique
   private boolean letmedespawn$persistentBeforeSlot;
   @Unique
   private boolean letmedespawn$persistentBeforeEquip;

   @Shadow
   public abstract boolean isPersistenceRequired();

   protected MobMixin(EntityType<? extends LivingEntity> entityType, Level level) {
      super(entityType, level);
   }

   @Override
   public boolean letmedespawn$isFromSpawner() {
      return this.letmedespawn$spawnedBySpawner;
   }

   @Override
   public void letmedespawn$markFromSpawner() {
      this.letmedespawn$spawnedBySpawner = true;
   }

   @Override
   public boolean letmedespawn$isFromTrialSpawner() {
      return this.letmedespawn$spawnedByTrialSpawner;
   }

   @Override
   public void letmedespawn$markFromTrialSpawner() {
      this.letmedespawn$spawnedByTrialSpawner = true;
   }

   @Override
   public BlockPos letmedespawn$getTrialSpawnerPos() {
      return this.letmedespawn$trialSpawnerPos;
   }

   @Override
   public void letmedespawn$setTrialSpawnerPos(BlockPos pos) {
      this.letmedespawn$trialSpawnerPos = pos;
   }

   @Override
   public boolean letmedespawn$isReleasedByTrialSpawner() {
      return this.letmedespawn$releasedByTrialSpawner;
   }

   @Override
   public void letmedespawn$releaseFromTrialSpawner() {
      this.letmedespawn$releasedByTrialSpawner = true;
      this.letmedespawn$trialSpawnerPos = null;
   }

   @Inject(method = "finalizeSpawn", at = @At("HEAD"))
   private void letmedespawn$trackSpawnReason(
      ServerLevelAccessor level,
      DifficultyInstance difficulty,
      EntitySpawnReason spawnReason,
      SpawnGroupData groupData,
      CallbackInfoReturnable<SpawnGroupData> cir
   ) {
      if (spawnReason == EntitySpawnReason.SPAWNER) {
         this.letmedespawn$spawnedBySpawner = true;
      } else if (spawnReason == EntitySpawnReason.TRIAL_SPAWNER) {
         this.letmedespawn$spawnedByTrialSpawner = true;
      }
   }

   @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
   private void letmedespawn$saveSpawnSource(ValueOutput output, CallbackInfo ci) {
      if (this.letmedespawn$spawnedBySpawner) {
         output.putBoolean("letmedespawn_spawner", true);
      }

      if (this.letmedespawn$spawnedByTrialSpawner) {
         output.putBoolean("letmedespawn_trial_spawner", true);
      }

      if (this.letmedespawn$trialSpawnerPos != null) {
         output.putLong("letmedespawn_trial_spawner_pos", this.letmedespawn$trialSpawnerPos.asLong());
      }

      if (this.letmedespawn$releasedByTrialSpawner) {
         output.putBoolean("letmedespawn_trial_released", true);
      }
   }

   @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
   private void letmedespawn$loadSpawnSource(ValueInput input, CallbackInfo ci) {
      this.letmedespawn$spawnedBySpawner = input.getBooleanOr("letmedespawn_spawner", this.letmedespawn$spawnedBySpawner);
      this.letmedespawn$spawnedByTrialSpawner = input.getBooleanOr("letmedespawn_trial_spawner", this.letmedespawn$spawnedByTrialSpawner);
      input.getLong("letmedespawn_trial_spawner_pos").ifPresent(pos -> this.letmedespawn$trialSpawnerPos = BlockPos.of(pos));
      this.letmedespawn$releasedByTrialSpawner = input.getBooleanOr("letmedespawn_trial_released", this.letmedespawn$releasedByTrialSpawner);
   }

   @Inject(method = "setPersistenceRequired", at = @At("HEAD"), cancellable = true)
   private void letmedespawn$preventSpawnerPersistence(CallbackInfo ci) {
      boolean despawnable = this.letmedespawn$spawnedByTrialSpawner && Constants.config.isTrialSpawnerDespawnEnabled()
         || this.letmedespawn$spawnedBySpawner && Constants.config.isStandardSpawnerDespawnEnabled();
      if (despawnable && !this.hasCustomName()) {
         ci.cancel();
      }
   }

   @Inject(method = "setItemSlotAndDropWhenKilled", at = @At("HEAD"))
   private void letmedespawn$beforeSetItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
      this.letmedespawn$persistentBeforeSlot = this.isPersistenceRequired();
   }

   @Inject(method = "setItemSlotAndDropWhenKilled", at = @At("TAIL"))
   private void letmedespawn$afterSetItemSlot(EquipmentSlot slot, ItemStack stack, CallbackInfo ci) {
      DespawnUtil.onItemEquipped((Mob)this, slot, this.letmedespawn$persistentBeforeSlot);
   }

   @Inject(method = "equipItemIfPossible", at = @At("HEAD"))
   private void letmedespawn$beforeEquip(ServerLevel level, ItemStack itemStack, CallbackInfoReturnable<ItemStack> cir) {
      this.letmedespawn$persistentBeforeEquip = this.isPersistenceRequired();
   }

   @Inject(method = "equipItemIfPossible", at = @At("RETURN"))
   private void letmedespawn$afterEquip(ServerLevel level, ItemStack itemStack, CallbackInfoReturnable<ItemStack> cir) {
      if (!((ItemStack)cir.getReturnValue()).isEmpty()) {
         Mob mob = (Mob)this;
         ((MobAccessor)mob).setPersistenceRequiredField(this.letmedespawn$persistentBeforeEquip || DespawnUtil.keepsPickupPersistence(mob));
      }
   }

   @Inject(
      method = "checkDespawn",
      at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;discard()V", ordinal = 1),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;discard()V", ordinal = 2)
      },
      cancellable = true
   )
   private void letmedespawn$beforeDespawn(CallbackInfo ci) {
      Mob mob = (Mob)this;
      if (!DespawnUtil.isCountedByTrialSpawner(mob) && !DespawnUtil.holdsPersistenceEnabler(mob)) {
         DespawnUtil.dropOnDespawn(mob);
      } else {
         ci.cancel();
      }
   }
}
