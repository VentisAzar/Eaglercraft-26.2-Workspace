package team.creative.creativecore.common.gui.control.collection;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.TooltipFlag.Default;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import team.creative.creativecore.common.gui.Align;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.util.mc.StackUtils;
import team.creative.creativecore.common.util.type.map.HashMapList;

public class GuiStackSelector extends GuiLabel {
   public GuiStackSelector(IGuiParent parent, String name, GuiStackSelector.StackCollector collector, boolean searchbar) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().setSearchbar(searchbar);
         this.dist().setCollector(collector);
         this.dist().updateCollectedStacks(false);
         this.dist().selectFirst(false);
      }

      this.setAlign(Align.CENTER);
   }

   public GuiStackSelector(IGuiParent parent, String name, GuiStackSelector.StackCollector collector) {
      this(parent, name, collector, true);
   }

   public GuiStackSelector.GuiStackSelectorDist dist() {
      return (GuiStackSelector.GuiStackSelectorDist)super.dist();
   }

   public GuiStackSelector setWidth(int width) {
      this.setDim(width, 14);
      return this;
   }

   public boolean hasSearchbar() {
      return this.dist() != null ? this.dist().hasSearchbar() : false;
   }

   public GuiStackSelector setSearchbar(boolean searchbar) {
      if (this.dist() != null) {
         this.dist().setSearchbar(searchbar);
      }

      return this;
   }

   public boolean selectFirst() {
      return this.dist() != null ? this.dist().selectFirst(true) : false;
   }

   public void updateCollectedStacks() {
      if (this.dist() != null) {
         this.dist().updateCollectedStacks(true);
      }
   }

   public boolean setSelectedForce(ItemStack stack) {
      return this.dist() != null ? this.dist().setSelectedForce(stack, true) : false;
   }

   public boolean setSelected(ItemStack stack) {
      return this.dist() != null ? this.dist().setSelected(stack, true) : false;
   }

   public HashMapList<String, ItemStack> getStacks() {
      return this.dist() != null ? this.dist().getStacks() : null;
   }

   public ItemStack getSelected() {
      return this.dist() != null ? this.dist().getSelected() : ItemStack.EMPTY;
   }

   public static boolean contains(String search, ItemStack stack) {
      if (search.isEmpty()) {
         return true;
      }

      if (getItemName(stack).toLowerCase().contains(search)) {
         return true;
      }

      for (Component line : stack.getTooltipLines(TooltipContext.EMPTY, null, Default.NORMAL)) {
         if (line.getString().toLowerCase().contains(search)) {
            return true;
         }
      }

      return false;
   }

   public static String getItemName(ItemStack stack) {
      String itemName = "";

      try {
         itemName = stack.getDisplayName().getString();
      } catch (Exception e) {
         itemName = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
      }

      return itemName;
   }

   public static class CreativeCollector extends GuiStackSelector.InventoryCollector {
      public CreativeCollector(GuiStackSelector.StackSelector selector) {
         super(selector);
      }

      @Override
      public HashMapList<String, ItemStack> collect(Player player) {
         HashMapList<String, ItemStack> stacks = super.collect(player);
         List<ItemStack> newStacks = new ArrayList<>();

         for (Item item : BuiltInRegistries.ITEM) {
            ItemStack stack = new ItemStack(item);
            if (this.selector.allow(stack)) {
               newStacks.add(stack);
            }
         }

         stacks.add("collector.all", newStacks);
         return stacks;
      }
   }

   public static class GuiBlockSelector extends GuiStackSelector.SearchSelector {
      @Override
      public boolean allow(ItemStack stack) {
         return super.allow(stack) ? !(Block.byItem(stack.getItem()) instanceof AirBlock) : false;
      }
   }

   public interface GuiStackSelectorDist extends GuiLabel.GuiLabelDist {
      void setCollector(GuiStackSelector.StackCollector var1);

      boolean hasSearchbar();

      void setSearchbar(boolean var1);

      boolean selectFirst(boolean var1);

      void updateCollectedStacks(boolean var1);

      boolean setSelectedForce(ItemStack var1, boolean var2);

      boolean setSelected(ItemStack var1, boolean var2);

      HashMapList<String, ItemStack> getStacks();

      ItemStack getSelected();
   }

   public static class InventoryCollector extends GuiStackSelector.StackCollector {
      public InventoryCollector(GuiStackSelector.StackSelector selector) {
         super(selector);
      }

      @Override
      public HashMapList<String, ItemStack> collect(Player player) {
         HashMapList<String, ItemStack> stacks = new HashMapList<>();
         if (player != null) {
            List<ItemStack> tempStacks = new ArrayList<>();

            for (ItemStack stack : player.inventoryMenu.getItems()) {
               if (!stack.isEmpty() && this.selector.allow(stack)) {
                  tempStacks.add(stack.copy());
               } else {
                  StackUtils.collect(stack, this.selector::allow, tempStacks);
               }
            }

            stacks.add("collector.inventory", tempStacks);
         }

         return stacks;
      }
   }

   public static class SearchSelector extends GuiStackSelector.StackSelector {
      public String search = "";

      @Override
      public boolean allow(ItemStack stack) {
         return GuiStackSelector.contains(this.search, stack);
      }
   }

   public abstract static class StackCollector {
      public GuiStackSelector.StackSelector selector;

      public StackCollector(GuiStackSelector.StackSelector selector) {
         this.selector = selector;
      }

      public abstract HashMapList<String, ItemStack> collect(Player var1);
   }

   public abstract static class StackSelector {
      public abstract boolean allow(ItemStack var1);
   }
}
