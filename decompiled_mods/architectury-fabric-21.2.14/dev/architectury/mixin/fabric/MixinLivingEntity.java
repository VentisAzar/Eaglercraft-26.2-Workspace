package dev.architectury.mixin.fabric;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.utils.value.DoubleValue;
import dev.architectury.utils.value.FloatValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {
   @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
   private void hurtServer(ServerLevel level, DamageSource damageSource, float f, CallbackInfoReturnable<Boolean> cir) {
      if (!(this instanceof Player)) {
         if (EntityEvent.LIVING_HURT.invoker().hurt((LivingEntity)this, damageSource, f).isFalse()) {
            cir.setReturnValue(false);
         }
      }
   }

   @WrapMethod(method = "causeFallDamage")
   private boolean livingFall(double distance, float damageMultiplier, DamageSource damageSource, Operation<Boolean> original) {
      final double[] newDistance = new double[]{distance};
      final float[] newMultiplier = new float[]{damageMultiplier};
      EventResult result = EntityEvent.LIVING_FALL.invoker().fall((LivingEntity)this, new DoubleValue() {
         @Override
         public double getAsDouble() {
            return newDistance[0];
         }

         public void accept(double value) {
            newDistance[0] = value;
         }
      }, new FloatValue() {
         @Override
         public float getAsFloat() {
            return newMultiplier[0];
         }

         public void accept(float value) {
            newMultiplier[0] = value;
         }
      });
      return result.isFalse() ? false : (Boolean)original.call(new Object[]{newDistance[0], newMultiplier[0], damageSource});
   }
}
