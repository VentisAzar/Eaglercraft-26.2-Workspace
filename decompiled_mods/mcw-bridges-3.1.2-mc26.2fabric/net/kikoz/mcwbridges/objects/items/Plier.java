package net.kikoz.mcwbridges.objects.items;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;

public class Plier extends Item {
   public Plier(Properties properties) {
      super(properties);
   }

   public void appendHoverText(ItemStack stack, TooltipContext tooltip, TooltipDisplay display, Consumer<Component> list, TooltipFlag flag) {
      list.accept(this.getDescription().withStyle(ChatFormatting.GRAY));
   }

   public MutableComponent getDescription() {
      return Component.translatable("mcwbridges.pliers.desc");
   }
}
