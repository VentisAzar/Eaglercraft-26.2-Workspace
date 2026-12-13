package team.creative.creativecore.common.gui.control.parent;

import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;

public class GuiScrollX extends GuiParent {
   public GuiScrollX(IGuiParent parent) {
      this(parent, "");
   }

   public GuiScrollX(IGuiParent parent, String name) {
      super(parent, name, GuiFlow.STACK_X);
   }

   public GuiScrollX.GuiScrollXDist dist() {
      return (GuiScrollX.GuiScrollXDist)super.dist();
   }

   public GuiScrollX setHovered() {
      if (this.dist() != null) {
         this.dist().setHovered();
      }

      return this;
   }

   public GuiScrollX setHover(boolean hover) {
      if (this.dist() != null) {
         this.dist().setHover(hover);
      }

      return this;
   }

   public GuiScrollX setDim(int width, int height) {
      return (GuiScrollX)super.setDim(width, height);
   }

   public GuiScrollX setDim(GuiSizeRule dim) {
      return (GuiScrollX)super.setDim(dim);
   }

   public GuiScrollX setExpandable() {
      return (GuiScrollX)super.setExpandable();
   }

   public interface GuiScrollXDist extends GuiParent.GuiParentDistHandler {
      void setHovered();

      void setHover(boolean var1);
   }
}
