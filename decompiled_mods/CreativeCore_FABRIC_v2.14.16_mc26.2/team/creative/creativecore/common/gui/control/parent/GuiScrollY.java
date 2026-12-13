package team.creative.creativecore.common.gui.control.parent;

import team.creative.creativecore.common.gui.GuiParent;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.flow.GuiFlow;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;
import team.creative.creativecore.common.gui.style.ControlFormatting;

public class GuiScrollY extends GuiParent {
   public GuiScrollY(IGuiParent parent) {
      this(parent, "");
   }

   public GuiScrollY(IGuiParent parent, String name) {
      super(parent, name, GuiFlow.STACK_Y);
   }

   public GuiScrollY.GuiScrollYDist dist() {
      return (GuiScrollY.GuiScrollYDist)super.dist();
   }

   public GuiScrollY setHovered() {
      if (this.dist() != null) {
         this.dist().setHovered();
      }

      return this;
   }

   public GuiScrollY setHover(boolean hover) {
      if (this.dist() != null) {
         this.dist().setHover(hover);
      }

      return this;
   }

   public GuiScrollY setScrollWhenCTRL() {
      if (this.dist() != null) {
         this.dist().setScrollWhenCTRL();
      }

      return this;
   }

   public GuiScrollY setFormatting(ControlFormatting formatting) {
      return (GuiScrollY)super.setFormatting(formatting);
   }

   public GuiScrollY setDim(int width, int height) {
      return (GuiScrollY)super.setDim(width, height);
   }

   public GuiScrollY setDim(GuiSizeRule dim) {
      return (GuiScrollY)super.setDim(dim);
   }

   public GuiScrollY setExpandable() {
      return (GuiScrollY)super.setExpandable();
   }

   public interface GuiScrollYDist extends GuiParent.GuiParentDistHandler {
      void setHovered();

      void setHover(boolean var1);

      void setScrollWhenCTRL();
   }
}
