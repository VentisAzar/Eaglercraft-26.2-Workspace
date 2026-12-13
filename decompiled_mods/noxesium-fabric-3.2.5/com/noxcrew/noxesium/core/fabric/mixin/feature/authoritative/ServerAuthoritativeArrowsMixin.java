package com.noxcrew.noxesium.core.fabric.mixin.feature.authoritative;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public class ServerAuthoritativeArrowsMixin {
   @Shadow
   @Final
   private static EntityDataAccessor<Byte> ID_FLAGS;

   @Unique
   public boolean noxesium$isServerAuthoritative() {
      AbstractArrow arrow = (AbstractArrow)this;
      Byte value = (Byte)arrow.getEntityData().get(ID_FLAGS);
      return (value & 64) != 0;
   }

   @Inject(method = "onHitEntity", at = @At("HEAD"), cancellable = true)
   public void onHitEntity(EntityHitResult p_36757_, CallbackInfo ci) {
      if (this.noxesium$isServerAuthoritative()) {
         ci.cancel();
      }
   }
}
