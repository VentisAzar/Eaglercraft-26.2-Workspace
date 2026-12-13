package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.flow.GuiSizeRule;
import team.creative.creativecore.common.gui.style.Icon;
import team.creative.creativecore.common.util.type.Color;

public class GuiCheckButtonIcon extends GuiButtonIcon {
   public GuiCheckButtonIcon(IGuiParent parent, String name, Icon on, Icon off, boolean state) {
      this(parent, name, on, off, state, null);
   }

   public GuiCheckButtonIcon(IGuiParent parent, String name, Icon on, Icon off, boolean state, Consumer<Integer> pressed) {
      super(parent, name, state ? on : off, pressed);
      if (this.dist() != null) {
         this.dist().setState(state, false);
         this.dist().setOnIcon(on);
         this.dist().setOffIcon(off);
      }
   }

   public GuiCheckButtonIcon.GuiCheckButtonIconDist dist() {
      return (GuiCheckButtonIcon.GuiCheckButtonIconDist)super.dist();
   }

   public GuiCheckButtonIcon setOnIcon(Icon icon) {
      if (this.dist() != null) {
         this.dist().setOnIcon(icon);
      }

      return this;
   }

   public GuiCheckButtonIcon setOffIcon(Icon icon) {
      if (this.dist() != null) {
         this.dist().setOffIcon(icon);
      }

      return this;
   }

   public GuiCheckButtonIcon setColor(Color color) {
      return (GuiCheckButtonIcon)super.setColor(color);
   }

   public GuiCheckButtonIcon setShadow(Color shadow) {
      return (GuiCheckButtonIcon)super.setShadow(shadow);
   }

   public GuiCheckButtonIcon setSquared(boolean squared) {
      return (GuiCheckButtonIcon)super.setSquared(squared);
   }

   public GuiCheckButtonIcon setDim(GuiSizeRule dim) {
      super.setDim(dim);
      return this;
   }

   public GuiCheckButtonIcon setDim(int width, int height) {
      super.setDim(width, height);
      return this;
   }

   public boolean getState() {
      return this.dist() != null ? this.dist().getState() : false;
   }

   public void setState(boolean value) {
      if (this.dist() != null) {
         this.dist().setState(value, true);
      }
   }

   public interface GuiCheckButtonIconDist extends GuiButtonIcon.GuiButtonIconDist {
      void setOnIcon(Icon var1);

      void setOffIcon(Icon var1);

      boolean getState();

      void setState(boolean var1, boolean var2);
   }
}
