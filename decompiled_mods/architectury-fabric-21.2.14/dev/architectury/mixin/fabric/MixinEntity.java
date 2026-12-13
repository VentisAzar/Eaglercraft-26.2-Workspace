package dev.architectury.mixin.fabric;

import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.hooks.level.entity.fabric.EntityHooksImpl;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class MixinEntity {
   @Inject(method = "hurtClient", at = @At("HEAD"), cancellable = true)
   private void hurtClient(DamageSource damageSource, CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof LivingEntity) {
         if (!(this instanceof Player)) {
            if (EntityEvent.LIVING_HURT.invoker().hurt((LivingEntity)this, damageSource, 0.0F).isFalse()) {
               cir.setReturnValue(false);
            }
         }
      }
   }

   @ModifyVariable(method = "setLevelCallback", argsOnly = true, ordinal = 0, at = @At("HEAD"))
   public EntityInLevelCallback modifyLevelCallback_setLevelCallback(EntityInLevelCallback callback) {
      return EntityHooksImpl.wrapEntityInLevelCallback((Entity)this, callback);
   }

   @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;ZZ)Z", at = @At("HEAD"), cancellable = true)
   private void startRiding(Entity vehicle, boolean force, boolean bl, CallbackInfoReturnable<Boolean> cir) {
      if (EntityEvent.MOUNT.invoker().mount((Entity)this, vehicle, true).isFalse()) {
         this.architectury$snapBack();
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
   private void removeVehicle(CallbackInfo ci) {
      Entity vehicle = ((Entity)this).getVehicle();
      if (vehicle != null && EntityEvent.MOUNT.invoker().mount((Entity)this, vehicle, false).isFalse()) {
         this.architectury$snapBack();
         ci.cancel();
      }
   }

   @Unique
   private void architectury$snapBack() {
      Entity self = (Entity)this;
      self.absSnapTo(self.getX(), self.getY(), self.getZ(), self.yRotO, self.xRotO);
   }
}
