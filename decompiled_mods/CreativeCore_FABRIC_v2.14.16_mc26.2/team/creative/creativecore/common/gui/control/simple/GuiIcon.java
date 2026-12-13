package team.creative.creativecore.common.gui.control.simple;

import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;
import team.creative.creativecore.common.gui.style.Icon;
import team.creative.creativecore.common.util.type.Color;

public class GuiIcon extends GuiControl {
   public GuiIcon(IGuiParent parent, String name, Icon icon) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().setIcon(icon);
      }
   }

   public GuiIcon.GuiIconDist dist() {
      return (GuiIcon.GuiIconDist)super.dist();
   }

   public GuiIcon setIcon(Icon icon) {
      if (this.dist() != null) {
         this.dist().setIcon(icon);
      }

      return this;
   }

   public GuiIcon setColor(Color color) {
      if (this.dist() != null) {
         this.dist().setColor(color);
      }

      return this;
   }

   public GuiIcon setShadow(Color shadowColor) {
      if (this.dist() != null) {
         this.dist().setShadow(shadowColor);
      }

      return this;
   }

   public GuiIcon setSquared(boolean squared) {
      if (this.dist() != null) {
         this.dist().setSquared(squared);
      }

      return this;
   }

   public GuiIcon setDim(int width, int height) {
      super.setDim(width, height);
      return this;
   }

   public GuiIcon setDim(GuiSizeRule dim) {
      super.setDim(dim);
      return this;
   }

   @Override
   public void init() {
   }

   @Override
   public void closed() {
   }

   @Override
   public void tick() {
   }

   public interface GuiIconDist extends GuiControlDistHandler {
      void setIcon(Icon var1);

      void setColor(Color var1);

      void setShadow(Color var1);

      void setSquared(boolean var1);
   }
}
