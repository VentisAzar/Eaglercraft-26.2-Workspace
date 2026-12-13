package com.noxcrew.noxesium.core.fabric.mixin.feature.item.handoverride;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.noxcrew.noxesium.core.fabric.util.InventoryHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class HandItemOverrideAttackFix {
   @WrapOperation(
      method = "getWeaponItem",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getMainHandItem()Lnet/minecraft/world/item/ItemStack;")
   )
   public ItemStack redirectGetMainHandItem(LivingEntity instance, Operation<ItemStack> original) {
      return instance instanceof Player player ? InventoryHelper.getRealSelected(player.getInventory()) : (ItemStack)original.call(new Object[]{instance});
   }
}
