package com.noxcrew.noxesium.core.fabric.mixin.fix;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ClientPacketListener.class)
public abstract class FixVehicleTeleportMixin {
   @WrapOperation(
      method = "handleEntityPositionSync",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hasIndirectPassenger(Lnet/minecraft/world/entity/Entity;)Z")
   )
   private boolean forceTeleportRider(Entity instance, Entity entity, Operation<Boolean> original) {
      if (instance.getVehicle() != null) {
         instance.getVehicle().positionRider(instance);
      }

      return (Boolean)original.call(new Object[]{instance, entity});
   }

   @WrapOperation(
      method = "handleTeleportEntity",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hasIndirectPassenger(Lnet/minecraft/world/entity/Entity;)Z")
   )
   private boolean forceTeleportLegacy(Entity instance, Entity entity, Operation<Boolean> original) {
      if (instance.getVehicle() != null) {
         instance.getVehicle().positionRider(instance);
      }

      return (Boolean)original.call(new Object[]{instance, entity});
   }
}
