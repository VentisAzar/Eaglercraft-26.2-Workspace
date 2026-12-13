package dev.isxander.yacl3.gui.controllers.dropdown;

import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.api.utils.MutableDimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerPopupWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class DropdownWidget<T> extends ControllerPopupWidget<AbstractDropdownController<T>> {
   public static final int MAX_SHOWN_NUMBER_OF_ITEMS = 7;
   public static final int DROPDOWN_PADDING = 2;
   private final AbstractDropdownControllerElement<T, ?> dropdownElement;
   protected Dimension<Integer> dropdownDim;
   protected int firstVisibleIndex = 0;
   protected int selectedIndex = 0;

   public DropdownWidget(
      AbstractDropdownController<T> control, YACLScreen screen, Dimension<Integer> dim, AbstractDropdownControllerElement<T, ?> dropdownElement
   ) {
      super(control, screen, dim, dropdownElement);
      this.dropdownElement = dropdownElement;
      this.setDimension(dim);
   }

   @Override
   public void setDimension(Dimension<Integer> dim) {
      super.setDimension(dim);
      int dropdownHeight = dim.height() * this.numberOfVisibleItems();
      int dropdownY = dim.y() - dropdownHeight - 2;
      if (dropdownY < this.screen.tabArea.top()) {
         dropdownY = dim.yLimit() + 2;
      }

      this.dropdownDim = Dimension.ofInt(dim.x(), dropdownY, dim.width(), dropdownHeight);
   }

   public int entryHeight() {
      return this.dropdownElement.getDimension().height();
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      if (this.dropdownLength() != 0) {
         int x = this.dropdownDim.x();
         int y1 = this.dropdownDim.y();
         int textureWidth = this.dropdownDim.width();
         int textureHeight = this.dropdownDim.height();
         graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.MENU_BACKGROUND, x, y1, 0.0F, 0.0F, textureWidth, textureHeight, 32, 32, -12632257);
         graphics.outline(this.dropdownDim.x(), this.dropdownDim.y(), this.dropdownDim.width(), this.dropdownDim.height(), -1);
         int y = this.dropdownDim.y() + 2 + this.entryHeight() * this.selectedVisibleIndex();
         graphics.fill(this.dropdownDim.x(), y, this.dropdownDim.xLimit(), y + this.entryHeight(), 2130706432);
         graphics.outline(this.dropdownDim.x(), y, this.dropdownDim.width(), this.entryHeight(), -1);
         MutableDimension<Integer> entryDimension = Dimension.ofInt(
            this.dropdownDim.x() - this.dropdownElement.getDecorationPadding(), this.dropdownDim.y() + 2, this.dropdownDim.width(), this.entryHeight()
         );

         for (int i = this.firstVisibleIndex; i < this.lastVisibleIndex(); i++) {
            this.dropdownElement.extractDropdownEntry(graphics, entryDimension, i);
            entryDimension.move(0, this.entryHeight());
         }
      }
   }

   public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
      if (this.isMouseOver(event.x(), event.y())) {
         this.dropdownElement.unfocus();
         return true;
      }

      if (this.dropdownElement.isMouseOver(event.x(), event.y())) {
         return this.dropdownElement.mouseClicked(event, doubleClick);
      }

      this.close();
      return false;
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.isMouseOver(mouseX, mouseY)) {
         if (vertical < 0.0) {
            this.scrollDown();
         } else {
            this.scrollUp();
         }

         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
      }
   }

   public void mouseMoved(double mouseX, double mouseY) {
      if (this.isMouseOver(mouseX, mouseY)) {
         int index = (int)((mouseY - this.dropdownDim.y().intValue()) / this.entryHeight());
         this.selectVisibleItem(index);
      }
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return this.dropdownDim.isPointInside((int)mouseX, (int)mouseY);
   }

   public boolean charTyped(@NonNull CharacterEvent event) {
      return this.dropdownElement.charTyped(event);
   }

   public int dropdownLength() {
      return this.dropdownElement.matchingValues.size();
   }

   public int numberOfVisibleItems() {
      return Math.min(7, this.dropdownLength());
   }

   public int lastVisibleIndex() {
      return Math.min(this.firstVisibleIndex + 7, this.dropdownLength());
   }

   public int selectedIndex() {
      return this.selectedIndex;
   }

   public void resetSelectedIndex() {
      this.selectedIndex = 0;
   }

   public int selectedVisibleIndex() {
      return this.selectedIndex - this.firstVisibleIndex;
   }

   public void selectVisibleItem(int visibleIndex) {
      this.selectedIndex = Math.min(this.firstVisibleIndex + visibleIndex, this.dropdownLength() - 1);
   }

   public void selectNextEntry() {
      if (this.selectedIndex == this.dropdownLength() - 1) {
         this.selectedIndex = 0;
      } else {
         this.selectedIndex++;
      }

      if (this.selectedIndex - this.firstVisibleIndex >= 3) {
         this.centerOnSelectedItem();
      }
   }

   public void selectPreviousEntry() {
      if (this.selectedIndex == 0) {
         this.selectedIndex = this.dropdownLength() - 1;
      } else {
         this.selectedIndex--;
      }

      if (this.selectedIndex - this.firstVisibleIndex <= 3) {
         this.centerOnSelectedItem();
      }
   }

   private void centerOnSelectedItem() {
      int begin = Math.max(0, this.selectedIndex - 3);
      int end = begin + 7;
      if (end >= this.dropdownLength()) {
         end = this.dropdownLength();
         begin = Math.max(0, end - 7);
      }

      this.firstVisibleIndex = begin;
   }

   public void scrollDown() {
      if (this.firstVisibleIndex + 1 + 7 <= this.dropdownLength()) {
         this.firstVisibleIndex++;
      }

      if (this.selectedIndex < this.firstVisibleIndex) {
         this.selectedIndex = this.firstVisibleIndex;
      }
   }

   public void scrollUp() {
      if (this.firstVisibleIndex > 0) {
         this.firstVisibleIndex--;
      }

      if (this.selectedIndex > this.firstVisibleIndex + 7 - 1) {
         this.selectedIndex = this.firstVisibleIndex + 7 - 1;
      }
   }

   @Override
   public void close() {
      this.dropdownElement.removeDropdownWidget();
   }

   @Override
   public Component popupTitle() {
      return Component.translatable("yacl.control.dropdown.dropdown_widget_title");
   }
}
