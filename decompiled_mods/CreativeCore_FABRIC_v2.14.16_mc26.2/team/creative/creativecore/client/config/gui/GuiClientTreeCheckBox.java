package team.creative.creativecore.client.config.gui;

import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.sounds.SoundEvents;
import team.creative.creativecore.client.gui.control.simple.GuiClientCheckBox;
import team.creative.creativecore.common.config.gui.ClientSyncGuiLayer;
import team.creative.creativecore.common.gui.event.GuiControlChangedEvent;

public class GuiClientTreeCheckBox<T extends ClientSyncGuiLayer.GuiTreeCheckBox> extends GuiClientCheckBox<T> {
   public GuiClientTreeCheckBox(T control) {
      super(control);
   }

   @Override
   public boolean mouseClicked(double x, double y, MouseButtonInfo info) {
      this.playSound(SoundEvents.UI_BUTTON_CLICK);
      this.value = !this.value;
      if (this.value) {
         this.control.entry.enable();
      } else {
         this.control.entry.disable();
      }

      this.raiseEvent(new GuiControlChangedEvent(this.control));
      return true;
   }
}
