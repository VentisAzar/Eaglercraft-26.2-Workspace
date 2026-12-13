package team.creative.creativecore.common.gui.control.simple;

import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.style.Icon;
import team.creative.creativecore.common.util.type.Color;

public class GuiStateButtonIcon extends GuiButtonIcon {
   public GuiStateButtonIcon(IGuiParent parent, String name, Icon... icons) {
      super(parent, name, icons[0], null);
      if (this.dist() != null) {
         this.dist().setIcons(false, icons);
      }
   }

   public GuiStateButtonIcon setState(int index) {
      if (this.dist() != null) {
         this.dist().setState(index, true);
      }

      return this;
   }

   public GuiStateButtonIcon.GuiStateButtonIconDist dist() {
      return (GuiStateButtonIcon.GuiStateButtonIconDist)super.dist();
   }

   public int getState() {
      return this.dist() != null ? this.dist().getState() : 0;
   }

   public GuiStateButtonIcon setShadow(Color shadow) {
      return (GuiStateButtonIcon)super.setShadow(shadow);
   }

   public GuiStateButtonIcon setColor(Color color) {
      return (GuiStateButtonIcon)super.setColor(color);
   }

   public void previousState() {
      if (this.dist() != null) {
         this.dist().previousState();
      }
   }

   public void nextState() {
      if (this.dist() != null) {
         this.dist().nextState();
      }
   }

   public interface GuiStateButtonIconDist extends GuiButtonIcon.GuiButtonIconDist {
      int getState();

      void setState(int var1, boolean var2);

      void setIcons(boolean var1, Icon... var2);

      void previousState();

      void nextState();
   }
}
