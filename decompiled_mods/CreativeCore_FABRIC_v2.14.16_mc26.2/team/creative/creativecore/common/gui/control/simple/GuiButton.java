package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import team.creative.creativecore.common.gui.IGuiParent;

public class GuiButton extends GuiLabel {
   public GuiButton(IGuiParent parent, String name, Consumer<Integer> pressed) {
      super(parent, name);
      this.setPressed(pressed);
   }

   public GuiButton.GuiButtonDist dist() {
      return (GuiButton.GuiButtonDist)super.dist();
   }

   public void setPressed(Consumer<Integer> pressed) {
      if (this.dist() != null) {
         this.dist().setPressed(pressed);
      }
   }

   public GuiButton setHoverEffect(boolean active) {
      if (this.dist() != null) {
         this.dist().setHoverEffect(active);
      }

      return this;
   }

   public interface GuiButtonDist extends GuiLabel.GuiLabelDist {
      void setPressed(Consumer<Integer> var1);

      void setHoverEffect(boolean var1);
   }
}
