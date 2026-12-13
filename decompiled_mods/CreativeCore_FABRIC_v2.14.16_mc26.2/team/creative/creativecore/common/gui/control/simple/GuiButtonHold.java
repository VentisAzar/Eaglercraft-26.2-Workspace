package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import team.creative.creativecore.common.gui.IGuiParent;

public class GuiButtonHold<T extends GuiButtonHold.GuiButtonHoldDist> extends GuiButton {
   public GuiButtonHold(IGuiParent parent, String name, Consumer<Integer> pressed) {
      super(parent, name, pressed);
   }

   public GuiButtonHold.GuiButtonHoldDist dist() {
      return (GuiButtonHold.GuiButtonHoldDist)super.dist();
   }

   @Override
   public void tick() {
      if (this.dist() != null) {
         this.dist().tick();
      }
   }

   public interface GuiButtonHoldDist extends GuiButton.GuiButtonDist {
      void tick();
   }
}
