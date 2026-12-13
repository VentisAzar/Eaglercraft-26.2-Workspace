package team.creative.creativecore.common.gui.control.simple;

import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.util.type.Color;

public class GuiColorPlate extends GuiControl {
   public GuiColorPlate(IGuiParent parent, String name, Color color) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().setColor(color, false);
      }
   }

   public GuiColorPlate.GuiColorPlateDist dist() {
      return (GuiColorPlate.GuiColorPlateDist)super.dist();
   }

   public void setColor(Color color) {
      if (this.dist() != null) {
         this.dist().setColor(color, true);
      }
   }

   public Color getColor() {
      return this.dist() != null ? this.dist().getColor() : Color.WHITE;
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

   public interface GuiColorPlateDist extends GuiControlDistHandler {
      void setColor(Color var1, boolean var2);

      Color getColor();
   }
}
