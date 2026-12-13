package team.creative.creativecore.client.gui.control.collection;

import java.util.ArrayList;
import java.util.Map.Entry;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import team.creative.creativecore.client.gui.control.parent.GuiClientScrollY;
import team.creative.creativecore.client.gui.extension.GuiExtensionCreator;
import team.creative.creativecore.common.gui.control.collection.GuiStackSelector;
import team.creative.creativecore.common.gui.control.collection.GuiStackSelectorExtension;
import team.creative.creativecore.common.gui.control.inventory.GuiInventoryGridPreview;
import team.creative.creativecore.common.gui.control.inventory.GuiSlotViewer;
import team.creative.creativecore.common.gui.control.simple.GuiLabel;
import team.creative.creativecore.common.gui.control.simple.GuiTextfield;
import team.creative.creativecore.common.util.type.map.HashMapList;

public class GuiClientStackSelectorExtension<T extends GuiStackSelectorExtension>
   extends GuiClientScrollY<T>
   implements GuiStackSelectorExtension.GuiStackSelectorExtensionDist {
   private GuiExtensionCreator<GuiClientStackSelector<?>, GuiStackSelectorExtension> creator;
   private String search = "";
   protected int cachedWidth;

   public GuiClientStackSelectorExtension(T control) {
      super(control);
      control.registerEventChanged(x -> {
         if (x.control.is("searchBar")) {
            this.search = ((GuiTextfield)x.control).getText();
            this.reloadControls();
         }
      });
      control.registerEventClick(event -> {
         if (event.control instanceof GuiSlotViewer && event.control.isParent(control)) {
            this.creator.parent.setSelected(((GuiSlotViewer)event.control).getStack(), true);
            this.playSound(SoundEvents.UI_BUTTON_CLICK);
            this.creator.close();
         }
      });
   }

   public void init(GuiExtensionCreator<GuiClientStackSelector<?>, GuiStackSelectorExtension> creator) {
      this.creator = creator;
      this.reloadControls();
   }

   public GuiExtensionCreator<GuiClientStackSelector<?>, GuiStackSelectorExtension> creator() {
      return this.creator;
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      super.mouseClicked(x, y, info);
      this.creator.markKeptFocus();
      return true;
   }

   @Override
   public void flowX(int width, int preferred) {
      this.cachedWidth = width;
      super.flowX(width, preferred);
   }

   @Override
   public void reflowInternal() {
      this.flowX(this.cachedWidth, this.preferredWidth(this.cachedWidth));
      this.flowY(this.cachedWidth, this.cachedHeight, this.preferredHeight(this.cachedWidth, this.cachedHeight));
   }

   public void reloadControls() {
      if (this.creator != null) {
         GuiClientStackSelector<?> comboBox = this.creator.parent;
         HashMapList<String, ItemStack> stacks = this.search != null && !this.search.isEmpty() ? new HashMapList<>() : comboBox.getStacks();
         if (this.search != null && !this.search.isEmpty()) {
            for (Entry<String, ArrayList<ItemStack>> entry : comboBox.getStacks().entrySet()) {
               for (ItemStack stack : entry.getValue()) {
                  if (GuiStackSelector.contains(this.search, stack)) {
                     stacks.add(entry.getKey(), stack);
                  }
               }
            }
         }

         GuiTextfield textfield = this.control.get("searchBar");
         this.control.clear();
         if (comboBox.hasSearchbar()) {
            if (textfield == null) {
               textfield = new GuiTextfield(this.control, "searchBar", this.search == null ? "" : this.search);
            }

            this.control.add(textfield.setExpandableX());
            textfield.dist().focus();
         }

         for (Entry<String, ArrayList<ItemStack>> entry : stacks.entrySet()) {
            if (!entry.getValue().isEmpty()) {
               this.control.add(new GuiLabel(this.control, "title").setTitle(Component.translatable(entry.getKey())));
               SimpleContainer container = new SimpleContainer(entry.getValue().size());
               int i = 0;

               for (ItemStack stack : entry.getValue()) {
                  container.setItem(i, stack);
                  i++;
               }

               this.control.add(new GuiInventoryGridPreview(this.control, entry.getKey(), container));
            }
         }

         if (this.control.hasGui()) {
            this.reflowInternal();
         }
      }
   }

   @Override
   public void looseFocus() {
      this.creator.markLostFocus();
   }
}
