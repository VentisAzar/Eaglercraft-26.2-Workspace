package team.creative.creativecore.client.gui.control.tree;

import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import team.creative.creativecore.client.gui.GuiClientParent;
import team.creative.creativecore.common.gui.control.tree.GuiTreeItem;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiClientTreeItem<T extends GuiTreeItem> extends GuiClientParent<T> {
   private GuiClientTreeItem.ItemClickState state = null;

   public GuiClientTreeItem(T control) {
      super(control);
   }

   @Override
   public void mouseMoved(double x, double y) {
      super.mouseMoved(x, y);
      if (this.state == GuiClientTreeItem.ItemClickState.CLICKED && !this.control.tree.isDragged() && !this.rect.inside(x, y) && !this.control.tree.keepOrder()
         )
       {
         this.control.tree.startDrag(this.control);
         this.state = GuiClientTreeItem.ItemClickState.DRAGGED;
      }
   }

   @Override
   public void mouseReleased(double x, double y, MouseButtonInfo info) {
      super.mouseReleased(x, y, info);
      if (this.state == GuiClientTreeItem.ItemClickState.CLICKED) {
         this.control.tree.select(this.control);
         this.playSound(SoundEvents.UI_BUTTON_CLICK);
         this.state = null;
      } else if (this.state == GuiClientTreeItem.ItemClickState.DRAGGED) {
         this.state = null;
         if (this.control.tree.endDrag()) {
            this.playSound(SoundEvents.UI_BUTTON_CLICK, 0.1F, 2.0F);
         }
      }
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      if (super.mouseClicked(x, y, info)) {
         return true;
      }

      this.state = GuiClientTreeItem.ItemClickState.CLICKED;
      return true;
   }

   @Override
   public boolean mouseDoubleClicked(double x, double y, MouseButtonInfo info) {
      this.control.toggle();
      this.control.tree.select(this.control);
      this.playSound(SoundEvents.UI_BUTTON_CLICK);
      return true;
   }

   @Override
   public boolean testForDoubleClick(double x, double y, MouseButtonInfo info) {
      return info.button() == 0;
   }

   @Override
   protected ControlFormatting defaultFormatting() {
      return this.state == GuiClientTreeItem.ItemClickState.DRAGGED ? ControlFormatting.OUTLINE : super.getControlFormatting();
   }

   private enum ItemClickState {
      CLICKED,
      DRAGGED;
   }
}
