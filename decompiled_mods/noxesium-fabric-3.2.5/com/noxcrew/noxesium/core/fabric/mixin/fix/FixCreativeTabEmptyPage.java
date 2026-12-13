package com.noxcrew.noxesium.core.fabric.mixin.fix;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.fabricmc.fabric.api.client.creativetab.v1.FabricCreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CreativeModeInventoryScreen.class)
public class FixCreativeTabEmptyPage {
   @WrapMethod(method = "getPage", remap = false)
   public int getPage(CreativeModeTab itemGroup, Operation<Integer> original) {
      FabricCreativeModeInventoryScreen fabricScreen = (FabricCreativeModeInventoryScreen)this;
      return Math.clamp(((Integer)original.call(new Object[]{itemGroup})).intValue(), 0, fabricScreen.getPageCount() - 1);
   }
}
