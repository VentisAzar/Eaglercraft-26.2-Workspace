package team.creative.creativecore.client.gui.control;

import net.minecraft.client.input.MouseButtonInfo;
import team.creative.creativecore.client.gui.GuiClientControl;
import team.creative.creativecore.common.gui.GuiControl;

public abstract class GuiFocusControl<T extends GuiControl> extends GuiClientControl<T> implements GuiControl.GuiFocusControlDist {
   private boolean focused = false;

   public GuiFocusControl(T control) {
      super(control);
   }

   @Override
   public boolean isFocused() {
      return this.focused;
   }

   @Override
   public void focus() {
      this.focused = true;
      this.focusChanged();
   }

   @Override
   public void looseFocus() {
      this.focused = false;
      this.focusChanged();
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.focus();
      return true;
   }

   protected void focusChanged() {
   }
}
