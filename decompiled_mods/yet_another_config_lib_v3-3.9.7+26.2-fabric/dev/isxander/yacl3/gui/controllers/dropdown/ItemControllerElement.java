package dev.isxander.yacl3.gui.controllers.dropdown;

import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.utils.ItemRegistryHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemControllerElement extends AbstractDropdownControllerElement<Item, Identifier> {
   private final ItemController itemController;
   protected Item currentItem = null;
   protected Map<Identifier, Item> matchingItems = new HashMap<>();

   public ItemControllerElement(ItemController control, YACLScreen screen, Dimension<Integer> dim) {
      super(control, screen, dim);
      this.itemController = control;
   }

   @Override
   protected void extractValueText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      Dimension<Integer> oldDimension = this.getDimension();
      this.setDimension(this.getDimension().withWidth(this.getDimension().width() - this.getDecorationPadding()));
      super.extractValueText(graphics, mouseX, mouseY, a);
      this.setDimension(oldDimension);
      if (this.currentItem != null) {
         this.extractFakeItem(
            graphics, this.currentItem, this.getDimension().xLimit() - this.getXPadding() - this.getDecorationPadding() + 2, this.getDimension().y() + 2
         );
      }
   }

   @Override
   public List<Identifier> computeMatchingValues() {
      List<Identifier> identifiers = ItemRegistryHelper.getMatchingItemIdentifiers(this.inputField).toList();
      this.currentItem = ItemRegistryHelper.getItemFromName(this.inputField, null);

      for (Identifier identifier : identifiers) {
         this.matchingItems.put(identifier, ItemRegistryHelper.getFromRegistry(BuiltInRegistries.ITEM, identifier));
      }

      return identifiers;
   }

   protected void extractDropdownEntry(GuiGraphicsExtractor graphics, Dimension<Integer> entryDimension, Identifier identifier) {
      super.extractDropdownEntry(graphics, entryDimension, identifier);
      this.extractFakeItem(graphics, this.matchingItems.get(identifier), entryDimension.xLimit() - 2, entryDimension.y() + 1);
   }

   private void extractFakeItem(GuiGraphicsExtractor graphics, Item item, int x, int y) {
      ItemStack stack = null;

      try {
         stack = new ItemStack(item);
      } catch (NullPointerException var7) {
      }

      if (stack != null) {
         graphics.fakeItem(stack, x, y);
      }
   }

   public String getString(Identifier identifier) {
      return identifier.toString();
   }

   @Override
   protected int getDecorationPadding() {
      return 16;
   }

   @Override
   protected int getDropdownEntryPadding() {
      return 4;
   }

   @Override
   protected int getControlWidth() {
      return super.getControlWidth() + this.getDecorationPadding();
   }

   @Override
   protected Component getValueText() {
      if (this.inputField.isEmpty() || this.itemController == null) {
         return super.getValueText();
      }

      if (this.inputFieldFocused) {
         return Component.literal(this.inputField);
      }

      Item item = this.itemController.option().pendingValue();
      ItemStack stack = null;

      try {
         stack = item.getDefaultInstance();
      } catch (NullPointerException var4) {
      }

      return (Component)(stack != null ? item.getName(stack) : Component.literal(item.toString()));
   }
}
