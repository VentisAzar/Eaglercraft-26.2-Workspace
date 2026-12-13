package com.noxcrew.noxesium.core.fabric.mixin.feature.item.handoverride;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.noxcrew.noxesium.api.component.GameComponents;
import com.noxcrew.noxesium.core.nms.registry.NmsGameComponentTypes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Inventory.class)
public abstract class HandItemOverrideInventoryMixin {
   @ModifyReturnValue(method = "getSelectedItem", at = @At("RETURN"))
   private ItemStack modifySelectedItem(ItemStack original) {
      if (original.isEmpty()) {
         ItemStack result = (ItemStack)GameComponents.getInstance().noxesium$getComponentOr(NmsGameComponentTypes.HAND_ITEM_OVERRIDE, () -> ItemStack.EMPTY);
         return result.isEmpty() ? original : result;
      } else {
         return original;
      }
   }
}
