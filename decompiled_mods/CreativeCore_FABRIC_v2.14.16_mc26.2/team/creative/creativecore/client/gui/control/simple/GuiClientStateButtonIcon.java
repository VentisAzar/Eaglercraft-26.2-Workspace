package team.creative.creativecore.client.gui.control.simple;

import net.minecraft.client.input.MouseButtonInfo;
import team.creative.creativecore.common.gui.control.simple.GuiStateButtonIcon;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;
import team.creative.creativecore.common.gui.style.Icon;

public class GuiClientStateButtonIcon<T extends GuiStateButtonIcon> extends GuiClientButtonIcon<T> implements GuiStateButtonIcon.GuiStateButtonIconDist {
   protected Icon[] states;
   private int index;

   public GuiClientStateButtonIcon(T control) {
      super(control);
   }

   @Override
   public int getState() {
      return this.index;
   }

   @Override
   public void setIcons(boolean notify, Icon... icons) {
      this.states = icons;
      this.setState(this.index, notify);
   }

   @Override
   public void setState(int index, boolean notify) {
      this.index = index;
      this.icon = this.states[index];
      if (notify) {
         this.raiseEvent(new GuiControlChangedEvent(this.control));
      }
   }

   @Override
   public void previousState() {
      int state = this.getState();
      if (--state < 0) {
         state = this.states.length - 1;
      }

      if (state >= this.states.length) {
         state = 0;
      }

      this.setState(state, true);
   }

   @Override
   public void nextState() {
      int state = this.getState();
      if (++state < 0) {
         state = this.states.length - 1;
      }

      if (state >= this.states.length) {
         state = 0;
      }

      this.setState(state, true);
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.nextState();
      return super.mouseClicked(x, y, info);
   }
}
