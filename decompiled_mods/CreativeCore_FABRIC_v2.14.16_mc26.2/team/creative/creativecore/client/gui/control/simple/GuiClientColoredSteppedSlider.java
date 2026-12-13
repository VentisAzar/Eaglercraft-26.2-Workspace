package team.creative.creativecore.client.gui.control.simple;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import team.creative.creativecore.client.render.gui.CreativeGuiGraphics;
import team.creative.creativecore.common.gui.control.simple.GuiColorPicker;
import team.creative.creativecore.common.gui.control.simple.GuiColoredSteppedSlider;
import team.creative.creativecore.common.util.math.geo.Rect;
import team.creative.creativecore.common.util.mc.ColorUtils;
import team.creative.creativecore.common.util.type.Color;

public class GuiClientColoredSteppedSlider<T extends GuiColoredSteppedSlider>
   extends GuiClientSteppedSlider<T>
   implements GuiColoredSteppedSlider.GuiColoredSteppedSliderDist {
   public GuiColorPicker picker;
   public ColorUtils.ColorPart part;

   public GuiClientColoredSteppedSlider(T control) {
      super(control);
   }

   @Override
   public void setPicker(GuiColorPicker picker) {
      this.picker = picker;
   }

   @Override
   public void setPart(ColorUtils.ColorPart part) {
      this.part = part;
   }

   @Override
   public void setValue(double value, boolean notify) {
      super.setValue((int)value, notify);
      if (this.part != null) {
         this.part.set(this.picker.color, this.getIntValue());
         this.picker.onColorChanged(true);
      }
   }

   @Override
   public void setValueSilent(int value) {
      this.value = Mth.clamp(value, (int)this.minValue, (int)this.maxValue);
      if (this.part != null) {
         this.part.set(this.picker.color, this.getIntValue());
      }
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor graphics, Rect controlRect, Rect realRect, double scale, int mouseX, int mouseY) {
      if (this.part == ColorUtils.ColorPart.ALPHA) {
         Color startColor = new Color(this.picker.color);
         startColor.setAlpha(0);
         Color endColor = new Color(this.picker.color);
         endColor.setAlpha(255);
         ((CreativeGuiGraphics)graphics)
            .horizontalGradientRect(0, 0, this.rect.getContentWidth(), this.rect.getContentHeight(), startColor.toInt(), endColor.toInt());
      } else {
         ((CreativeGuiGraphics)graphics)
            .horizontalGradientMaskRect(0, 0, this.rect.getContentWidth(), this.rect.getContentHeight(), this.picker.color.toInt(), this.part.code);
      }

      super.renderContent(graphics, controlRect, realRect, scale, mouseX, mouseY);
   }
}
