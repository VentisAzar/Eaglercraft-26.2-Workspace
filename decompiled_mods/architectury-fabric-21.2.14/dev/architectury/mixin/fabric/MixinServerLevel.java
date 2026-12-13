package dev.architectury.mixin.fabric;

import com.llamalad7.mixinextras.sugar.Local;
import dev.architectury.event.events.common.ExplosionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.hooks.fabric.PersistentEntitySectionManagerHooks;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public class MixinServerLevel {
   @Shadow
   @Final
   private PersistentEntitySectionManager<Entity> entityManager;

   @Inject(method = "save", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerChunkCache;save(Z)V"))
   private void save(ProgressListener progressListener, boolean bl, boolean bl2, CallbackInfo ci) {
      LifecycleEvent.SERVER_LEVEL_SAVE.invoker().act((ServerLevel)this);
   }

   @Inject(
      method = "addEntity",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/entity/PersistentEntitySectionManager;addNewEntity(Lnet/minecraft/world/level/entity/EntityAccess;)Z"
      ),
      cancellable = true
   )
   private void addEntity(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      ((PersistentEntitySectionManagerHooks)this.entityManager).architectury_attachLevel((ServerLevel)this);
   }

   @Inject(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerExplosion;explode()I"), cancellable = true)
   private void explodePre(
      Entity entity,
      DamageSource damageSource,
      ExplosionDamageCalculator explosionDamageCalculator,
      double d,
      double e,
      double f,
      float g,
      boolean bl,
      ExplosionInteraction explosionInteraction,
      ParticleOptions particleOptions,
      ParticleOptions particleOptions2,
      WeightedList<ExplosionParticleInfo> weightedList,
      Holder<SoundEvent> holder,
      CallbackInfo ci,
      @Local ServerExplosion explosion
   ) {
      if (ExplosionEvent.PRE.invoker().explode((Level)this, explosion).isFalse()) {
         ci.cancel();
      }
   }
}
