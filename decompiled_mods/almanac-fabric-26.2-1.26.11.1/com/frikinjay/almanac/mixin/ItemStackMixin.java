package com.frikinjay.almanac.mixin;

import com.frikinjay.almanac.util.ItemNBTUtil;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
   @Inject(method = "split", at = @At("HEAD"))
   private void almanac$splitInject(CallbackInfoReturnable<ItemStack> cir) {
      ItemNBTUtil.checkAndFix((ItemStack)this);
   }

   @Inject(method = "copy", at = @At("HEAD"))
   private void almanac$copyInject(CallbackInfoReturnable<ItemStack> cir) {
      ItemNBTUtil.checkAndFix((ItemStack)this);
   }

   @Inject(method = "isSameItemSameComponents", at = @At("HEAD"))
   private static void almanac$isSameItemSameTagsInject(ItemStack stack1, ItemStack stack2, CallbackInfoReturnable<Boolean> cir) {
      ItemNBTUtil.checkAndFix(stack1);
      ItemNBTUtil.checkAndFix(stack2);
   }
}
