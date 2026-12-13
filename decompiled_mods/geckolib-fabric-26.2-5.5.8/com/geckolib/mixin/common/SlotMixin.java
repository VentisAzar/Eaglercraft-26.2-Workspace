package com.geckolib.mixin.common;

import com.geckolib.GeckoLibConstants;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Slot.class)
public class SlotMixin {
   @WrapOperation(
      method = "safeClone",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;copyWithCount(I)Lnet/minecraft/world/item/ItemStack;")
   )
   public ItemStack geckolib$removeGeckolibIdOnCopy(ItemStack instance, int count, Operation<ItemStack> original) {
      ItemStack copy = (ItemStack)original.call(new Object[]{instance, count});
      if (copy.has(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get())) {
         copy.remove(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get());
      }

      return copy;
   }
}
