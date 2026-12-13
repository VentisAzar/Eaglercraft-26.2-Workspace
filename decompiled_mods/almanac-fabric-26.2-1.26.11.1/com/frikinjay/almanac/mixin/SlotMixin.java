package com.frikinjay.almanac.mixin;

import com.frikinjay.almanac.util.ItemNBTUtil;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class SlotMixin {
   @Inject(method = "getItem", at = @At("RETURN"))
   private void almanac$getItemInject(CallbackInfoReturnable<ItemStack> cir) {
      ItemNBTUtil.checkAndFix((ItemStack)cir.getReturnValue());
   }

   @Inject(method = "set", at = @At("HEAD"))
   private void almanac$setInject(ItemStack stack, CallbackInfo ci) {
      ItemNBTUtil.checkAndFix(stack);
   }

   @Inject(method = "onQuickCraft(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
   private void almanac$onQuickCraftInject(ItemStack stack1, ItemStack stack2, CallbackInfo ci) {
      ItemNBTUtil.checkAndFix(stack1);
      ItemNBTUtil.checkAndFix(stack2);
   }

   @Inject(method = "onTake", at = @At("HEAD"))
   private void almanac$onTakeInject(Player player, ItemStack stack, CallbackInfo ci) {
      ItemNBTUtil.checkAndFix(stack);
   }

   @Inject(method = "mayPlace", at = @At("HEAD"))
   private void almanac$mayPlaceInject(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      ItemNBTUtil.checkAndFix(stack);
   }
}
