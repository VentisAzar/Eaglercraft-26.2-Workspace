package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.style.Icon;
import team.creative.creativecore.common.util.type.Color;

public class GuiButtonIcon extends GuiIcon {
   public GuiButtonIcon(IGuiParent parent, String name, Icon icon, Consumer<Integer> pressed) {
      super(parent, name, icon);
      if (this.dist() != null) {
         this.dist().setPressed(pressed);
      }
   }

   public GuiButtonIcon.GuiButtonIconDist dist() {
      return (GuiButtonIcon.GuiButtonIconDist)super.dist();
   }

   public GuiButtonIcon setIcon(Icon icon) {
      super.setIcon(icon);
      return this;
   }

   public GuiButtonIcon setColor(Color color) {
      super.setColor(color);
      return this;
   }

   public GuiButtonIcon setShadow(Color colorShadow) {
      super.setShadow(colorShadow);
      return this;
   }

   public GuiButtonIcon setSquared(boolean squared) {
      super.setSquared(squared);
      return this;
   }

   public interface GuiButtonIconDist extends GuiIcon.GuiIconDist {
      void setPressed(Consumer<Integer> var1);
   }
}
