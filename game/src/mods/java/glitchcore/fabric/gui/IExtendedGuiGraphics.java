package glitchcore.fabric.gui;

import net.minecraft.world.item.ItemStack;

public interface IExtendedGuiGraphics {
   ItemStack getCurrentTooltipStack();

   void setCurrentTooltipStack(ItemStack var1);
}
