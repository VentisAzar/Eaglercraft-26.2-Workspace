package team.creative.creativecore.client.gui.control.simple;

import org.apache.commons.lang3.ArrayUtils;
import team.creative.creativecore.common.gui.control.simple.GuiArraySlider;

public class GuiClientArraySlider<T extends GuiArraySlider> extends GuiClientSteppedSlider<T> implements GuiArraySlider.GuiArraySliderDist {
   public String[] values;

   public GuiClientArraySlider(T control) {
      super(control);
   }

   @Override
   public String getTextByValue() {
      return this.getIntValue() > this.values.length ? "" : this.values[this.getIntValue()];
   }

   @Override
   public void select(String value, boolean notify) {
      this.setValue(ArrayUtils.indexOf(this.values, value), notify);
   }

   @Override
   public void setValues(String[] values, boolean notify) {
      this.setMinValue(0.0);
      this.setMaxValue(values.length - 1);
      this.values = values;
      this.setValue(0.0, notify);
   }

   @Override
   public String get() {
      return this.values[this.getIntValue()];
   }
}
