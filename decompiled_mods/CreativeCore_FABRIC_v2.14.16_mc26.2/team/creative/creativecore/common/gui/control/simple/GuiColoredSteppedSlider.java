package team.creative.creativecore.common.gui.control.simple;

import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.util.mc.ColorUtils;

public class GuiColoredSteppedSlider extends GuiSteppedSlider {
   public GuiColoredSteppedSlider(IGuiParent parent, String name, GuiColorPicker picker, ColorUtils.ColorPart part) {
      super(parent, name, part.get(picker.color), 0, 255);
      if (this.dist() != null) {
         this.dist().setPicker(picker);
         this.dist().setPart(part);
      }
   }

   public void setValueSilent(int value) {
      if (this.dist() != null) {
         this.dist().setValueSilent(value);
      }
   }

   public GuiColoredSteppedSlider.GuiColoredSteppedSliderDist dist() {
      return (GuiColoredSteppedSlider.GuiColoredSteppedSliderDist)super.dist();
   }

   public interface GuiColoredSteppedSliderDist extends GuiSteppedSlider.GuiSteppedSliderDist {
      void setPicker(GuiColorPicker var1);

      void setPart(ColorUtils.ColorPart var1);

      void setValueSilent(int var1);
   }
}
