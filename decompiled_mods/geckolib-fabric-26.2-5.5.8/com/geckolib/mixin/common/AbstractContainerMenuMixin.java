package com.geckolib.mixin.common;

import com.geckolib.GeckoLibConstants;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractContainerMenu.class)
public class AbstractContainerMenuMixin {
   @WrapOperation(
      method = "triggerSlotListeners",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"
      )
   )
   public boolean geckolib$allowLazyStackIdParity(ItemStack stack, ItemStack other, Operation<Boolean> original) {
      return (Boolean)original.call(new Object[]{stack, other})
         && ((Number)stack.getOrDefault(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get(), Integer.MIN_VALUE))
            .equals(other.getOrDefault(GeckoLibConstants.STACK_ANIMATABLE_ID_COMPONENT.get(), Integer.MIN_VALUE));
   }

   @WrapOperation(
      method = "doClick",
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
