package com.noxcrew.noxesium.core.fabric.mixin.fix.mouse;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class FixMouseInventoryKeys {
   @Shadow
   protected @Nullable Slot hoveredSlot;

   @Shadow
   public abstract void onClose();

   @Shadow
   protected abstract void slotClicked(Slot var1, int var2, int var3, ContainerInput var4);

   @Inject(
      method = "mouseClicked",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;",
         shift = Shift.BEFORE
      ),
      cancellable = true
   )
   public void onClickMouse(MouseButtonEvent mouseButtonEvent, boolean bl, CallbackInfoReturnable<Boolean> cir) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.options.keyInventory.matchesMouse(mouseButtonEvent)) {
         this.onClose();
         cir.setReturnValue(true);
      } else if (this.hoveredSlot != null && this.hoveredSlot.hasItem() && minecraft.options.keyDrop.matchesMouse(mouseButtonEvent)) {
         this.slotClicked(this.hoveredSlot, this.hoveredSlot.index, mouseButtonEvent.hasControlDown() ? 1 : 0, ContainerInput.THROW);
         cir.setReturnValue(false);
      }
   }
}
