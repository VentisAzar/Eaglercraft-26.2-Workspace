package net.fabricmc.fabric.mixin.item;

import net.fabricmc.fabric.api.item.v1.EquipmentSlotProvider;
import net.fabricmc.fabric.impl.item.ItemExtensions;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
   @Inject(method = "getEquipmentSlotForItem", at = @At("HEAD"), cancellable = true)
   private void onGetPreferredEquipmentSlot(ItemStack stack, CallbackInfoReturnable<EquipmentSlot> info) {
      EquipmentSlotProvider equipmentSlotProvider = ((ItemExtensions)stack.getItem()).fabric_getEquipmentSlotProvider();
      if (equipmentSlotProvider != null) {
         info.setReturnValue(equipmentSlotProvider.getEquipmentSlotForItem((LivingEntity)this, stack));
      }
   }
}
