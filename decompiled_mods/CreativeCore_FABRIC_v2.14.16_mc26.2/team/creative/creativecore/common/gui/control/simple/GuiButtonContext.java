package team.creative.creativecore.common.gui.control.simple;

import java.util.function.Consumer;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.util.text.TextMapBuilder;

public class GuiButtonContext extends GuiButton {
   public GuiButtonContext(IGuiParent parent, String name, TextMapBuilder<Consumer<Integer>> map) {
      super(parent, name, map.first());
      if (this.dist() != null) {
         this.dist().set(map, false);
      }
   }

   public GuiButtonContext.GuiButtonContextDist dist() {
      return (GuiButtonContext.GuiButtonContextDist)super.dist();
   }

   public GuiButtonContext set(TextMapBuilder<Consumer<Integer>> map) {
      if (this.dist() != null) {
         this.dist().set(map, true);
      }

      return this;
   }

   public interface GuiButtonContextDist extends GuiButton.GuiButtonDist {
      void set(TextMapBuilder<Consumer<Integer>> var1, boolean var2);
   }
}
