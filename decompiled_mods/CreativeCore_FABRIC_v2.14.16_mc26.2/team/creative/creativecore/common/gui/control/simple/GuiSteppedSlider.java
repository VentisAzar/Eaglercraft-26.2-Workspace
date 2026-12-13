package team.creative.creativecore.common.gui.control.simple;

import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.parser.IntValueParser;

public class GuiSteppedSlider extends GuiSlider {
   public GuiSteppedSlider(IGuiParent parent, String name, int value, int min, int max) {
      this(parent, name, value, min, max, IntValueParser.NONE);
   }

   public GuiSteppedSlider(IGuiParent parent, String name, int value, int min, int max, IntValueParser parser) {
      super(parent, name, value, min, max);
      if (this.dist() != null) {
         this.dist().setSteppedParser(parser);
      }
   }

   public GuiSteppedSlider.GuiSteppedSliderDist dist() {
      return (GuiSteppedSlider.GuiSteppedSliderDist)super.dist();
   }

   public void stepUp() {
      this.setValue(this.getValue() + 1.0);
   }

   public void stepDown() {
      this.setValue(this.getValue() - 1.0);
   }

   @Override
   public void setValue(double value) {
      super.setValue((int)value);
   }

   @Override
   public void setMaxValue(double maxValue) {
      super.setMaxValue((int)maxValue);
   }

   @Override
   public void setMinValue(double minValue) {
      super.setMinValue((int)minValue);
   }

   @Override
   public double getValue() {
      return (int)super.getValue();
   }

   @Override
   public double getMinValue() {
      return (int)super.getMinValue();
   }

   @Override
   public double getMaxValue() {
      return (int)super.getMaxValue();
   }

   public int getIntValue() {
      return this.dist() != null ? this.dist().getIntValue() : 0;
   }

   public int getIntMaxValue() {
      return this.dist() != null ? this.dist().getIntMaxValue() : 1;
   }

   public int getIntMinValue() {
      return this.dist() != null ? this.dist().getIntMinValue() : 0;
   }

   public interface GuiSteppedSliderDist extends GuiSlider.GuiSliderDist {
      void setSteppedParser(IntValueParser var1);

      int getIntValue();

      int getIntMaxValue();

      int getIntMinValue();
   }
}
