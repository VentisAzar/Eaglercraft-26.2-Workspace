package net.kikoz.mcwbridges.util;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class BlockItemWithInfo extends BlockItem {
   public BlockItemWithInfo(Block block, Properties prop) {
      super(block, prop);
   }

   public void appendHoverText(ItemStack stack, TooltipContext tooltip, TooltipDisplay display, Consumer<Component> list, TooltipFlag flag) {
      list.accept(this.getDescription().withStyle(ChatFormatting.GRAY));
   }

   public MutableComponent getDescription() {
      return Component.translatable("mcwbridges.bridges.desc");
   }
}
