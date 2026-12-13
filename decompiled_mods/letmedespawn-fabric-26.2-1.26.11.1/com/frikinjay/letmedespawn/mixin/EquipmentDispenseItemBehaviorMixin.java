package com.frikinjay.letmedespawn.mixin;

import com.frikinjay.letmedespawn.util.DespawnUtil;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.dispenser.EquipmentDispenseItemBehavior;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EquipmentDispenseItemBehavior.class)
public class EquipmentDispenseItemBehaviorMixin {
   @WrapOperation(method = "dispenseEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;setPersistenceRequired()V"))
   private static void letmedespawn$dispensedItem(Mob mob, Operation<Void> original, @Local EquipmentSlot slot) {
      DespawnUtil.onItemEquipped(mob, slot, mob.isPersistenceRequired());
   }
}
