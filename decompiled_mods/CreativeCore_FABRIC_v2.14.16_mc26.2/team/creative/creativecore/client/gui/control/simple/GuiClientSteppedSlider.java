package team.creative.creativecore.client.gui.control.simple;

import net.minecraft.client.Minecraft;
import team.creative.creativecore.common.gui.control.simple.GuiSteppedSlider;
import team.creative.creativecore.common.gui.control.simple.GuiTextfield;
import team.creative.creativecore.common.gui.parser.IntValueParser;

public class GuiClientSteppedSlider<T extends GuiSteppedSlider> extends GuiClientSlider<T> implements GuiSteppedSlider.GuiSteppedSliderDist {
   private IntValueParser steppedParser;

   public GuiClientSteppedSlider(T control) {
      super(control);
   }

   @Override
   public void setSteppedParser(IntValueParser steppedParser) {
      this.steppedParser = steppedParser;
   }

   @Override
   public boolean mouseScrolled(double x, double y, double scrolled) {
      this.setValue(this.getIntValue() + (Minecraft.getInstance().hasShiftDown() ? 10 : 1) * (scrolled > 0.0 ? 1 : -1), true);
      return true;
   }

   @Override
   public String getTextByValue() {
      return this.steppedParser.parse(this.getIntValue(), this.getIntMaxValue());
   }

   @Override
   public String getTextfieldValue() {
      return this.getTextByValue();
   }

   @Override
   public void mouseMoved(double x, double y) {
      super.mouseMoved(x, y);
      this.value = (int)this.value;
   }

   @Override
   protected GuiTextfield createTextfield() {
      return super.createTextfield().setNumbersIncludingNegativeOnly();
   }

   @Override
   public int getIntValue() {
      return (int)this.getValue();
   }

   @Override
   public int getIntMaxValue() {
      return (int)this.getMaxValue();
   }

   @Override
   public int getIntMinValue() {
      return (int)this.getMinValue();
   }
}
