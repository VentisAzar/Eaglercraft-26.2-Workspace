package net.fabricmc.fabric.mixin.entity.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.mojang.datafixers.util.Either;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayer.RespawnConfig;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Player.BedSleepingProblem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin extends LivingEntityMixin {
   @Shadow
   public abstract ServerLevel level();

   @Inject(
      method = "die",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;getKillCredit()Lnet/minecraft/world/entity/LivingEntity;")
   )
   private void callOnKillForPlayer(DamageSource source, CallbackInfo ci) {
      Entity attacker = source.getEntity();
      if (attacker != null) {
         attacker.killedEntity(this.level(), (ServerPlayer)this, source);
         ((ServerEntityCombatEvents.AfterKilledOtherEntity)ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker())
            .afterKilledOtherEntity(this.level(), attacker, (ServerPlayer)this, source);
      }
   }

   @Inject(method = "die", at = @At("TAIL"))
   private void notifyDeath(DamageSource source, CallbackInfo ci) {
      ((ServerLivingEntityEvents.AfterDeath)ServerLivingEntityEvents.AFTER_DEATH.invoker()).afterDeath((ServerPlayer)this, source);
   }

   @Inject(method = "triggerDimensionChangeTriggers(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"))
   private void afterLevelChanged(ServerLevel origin, CallbackInfo ci) {
      ((ServerEntityLevelChangeEvents.AfterPlayerChange)ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.invoker())
         .afterChangeLevel((ServerPlayer)this, origin, this.level());
   }

   @Inject(method = "restoreFrom", at = @At("TAIL"))
   private void onCopyFrom(ServerPlayer oldPlayer, boolean alive, CallbackInfo ci) {
      ((ServerPlayerEvents.CopyFrom)ServerPlayerEvents.COPY_FROM.invoker()).copyFromPlayer(oldPlayer, (ServerPlayer)this, alive);
   }

   @WrapOperation(
      method = "startSleepInBed",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/state/BlockState;getValue(Lnet/minecraft/world/level/block/state/properties/Property;)Ljava/lang/Comparable;"
      )
   )
   private Comparable<?> redirectSleepDirection(
      BlockState instance,
      Property<Direction> property,
      Operation<Comparable<Direction>> original,
      BlockPos pos,
      @Cancellable CallbackInfoReturnable<Either<BedSleepingProblem, Unit>> cir
   ) {
      Direction initial = (Direction)(instance.hasProperty(property) ? (Comparable)original.call(new Object[]{instance, property}) : null);
      Direction dir = ((EntitySleepEvents.ModifySleepingDirection)EntitySleepEvents.MODIFY_SLEEPING_DIRECTION.invoker())
         .modifySleepDirection((LivingEntity)this, pos, initial);
      if (dir == null) {
         cir.setReturnValue(Either.left(BedSleepingProblem.OTHER_PROBLEM));
      }

      return dir;
   }

   @WrapOperation(
      method = "startSleepInBed",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerPlayer;setRespawnPosition(Lnet/minecraft/server/level/ServerPlayer$RespawnConfig;Z)V"
      )
   )
   private void onSetSpawnPoint(ServerPlayer player, RespawnConfig spawnPoint, boolean sendMessage, Operation<Void> original) {
      if (((EntitySleepEvents.AllowSettingSpawn)EntitySleepEvents.ALLOW_SETTING_SPAWN.invoker()).allowSettingSpawn(player, spawnPoint.respawnData().pos())) {
         original.call(new Object[]{player, spawnPoint, sendMessage});
      }
   }

   @Redirect(method = "startSleepInBed", at = @At(value = "INVOKE", target = "Ljava/util/List;isEmpty()Z"))
   private boolean hasNoMonstersNearby(List<Monster> monsters, BlockPos pos) {
      boolean vanillaResult = monsters.isEmpty();
      EventResult result = ((EntitySleepEvents.AllowNearbyMonsters)EntitySleepEvents.ALLOW_NEARBY_MONSTERS.invoker())
         .allowNearbyMonsters((Player)this, pos, vanillaResult);
      return result.allowAction(vanillaResult);
   }
}
