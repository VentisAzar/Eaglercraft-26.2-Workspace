package net.fabricmc.fabric.mixin.item;

import net.fabricmc.fabric.api.item.v1.ItemClickBehaviorCallback;
import net.fabricmc.fabric.api.util.EventResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerMenu.class)
abstract class AbstractContainerMenuMixin {
   @Inject(method = "tryItemClickBehaviourOverride", at = @At("HEAD"), cancellable = true)
   private void overrideContainerMenuItemClickBehaviour(
      Player player, ClickAction clickAction, Slot slot, ItemStack clicked, ItemStack carried, CallbackInfoReturnable<Boolean> callback
   ) {
      EventResult result = ((ItemClickBehaviorCallback)ItemClickBehaviorCallback.EVENT.invoker())
         .onItemClickBehavior(clicked, slot, carried, this.createCarriedSlotAccess(), clickAction, player);
      if (result != EventResult.PASS) {
         callback.setReturnValue(!result.allowAction());
      }
   }

   @Shadow
   private SlotAccess createCarriedSlotAccess() {
      throw new RuntimeException();
   }
}
