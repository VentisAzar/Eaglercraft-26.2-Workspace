package com.noxcrew.noxesium.core.fabric.mixin.feature.item;

import com.noxcrew.noxesium.core.registry.CommonItemComponentTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Slot.class)
public abstract class UnmovableSlotMixin {
   @Shadow
   public abstract ItemStack getItem();

   @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
   public void preventMovingImmovables(Player player, CallbackInfoReturnable<Boolean> cir) {
      if (this.getItem().noxesium$hasComponent(CommonItemComponentTypes.IMMOVABLE)) {
         cir.setReturnValue(false);
      }
   }
}
