package team.creative.creativecore.client.gui.control.simple;

import net.minecraft.client.input.MouseButtonInfo;
import team.creative.creativecore.common.gui.control.simple.GuiCheckButtonIcon;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.style.Icon;

public class GuiClientCheckButtonIcon<T extends GuiCheckButtonIcon> extends GuiClientButtonIcon<T> implements GuiCheckButtonIcon.GuiCheckButtonIconDist {
   protected Icon on;
   protected Icon off;
   public boolean value;

   public GuiClientCheckButtonIcon(T control) {
      super(control);
   }

   @Override
   public void setOnIcon(Icon icon) {
      this.on = icon;
   }

   @Override
   public void setOffIcon(Icon icon) {
      this.off = icon;
   }

   @Override
   public boolean getState() {
      return this.value;
   }

   @Override
   public void setState(boolean value, boolean notify) {
      this.value = value;
      this.setIcon(value ? this.on : this.off);
      if (notify) {
         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.setState(!this.value, true);
      return super.mouseClicked(x, y, info);
   }
}
