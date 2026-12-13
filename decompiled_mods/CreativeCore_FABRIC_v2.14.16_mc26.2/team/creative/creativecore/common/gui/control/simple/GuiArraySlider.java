package team.creative.creativecore.common.gui.control.simple;

import org.apache.commons.lang3.ArrayUtils;
import team.creative.creativecore.common.gui.IGuiParent;

public class GuiArraySlider extends GuiSteppedSlider {
   public GuiArraySlider(IGuiParent parent, String name, String value, String... values) {
      super(parent, name, ArrayUtils.indexOf(values, value), 0, values.length - 1);
      if (this.dist() != null) {
         this.dist().setValues(values, false);
      }
   }

   public GuiArraySlider(IGuiParent parent, String name) {
      this(parent, name, "", "");
   }

   public GuiArraySlider.GuiArraySliderDist dist() {
      return (GuiArraySlider.GuiArraySliderDist)super.dist();
   }

   public void select(String value) {
      if (this.dist() != null) {
         this.dist().select(value, true);
      }
   }

   public void setValues(String[] values) {
      if (this.dist() != null) {
         this.dist().setValues(values, true);
      }
   }

   public String get() {
      return this.dist() != null ? this.dist().get() : "";
   }

   public interface GuiArraySliderDist extends GuiSteppedSlider.GuiSteppedSliderDist {
      void select(String var1, boolean var2);

      void setValues(String[] var1, boolean var2);

      String get();
   }
}
