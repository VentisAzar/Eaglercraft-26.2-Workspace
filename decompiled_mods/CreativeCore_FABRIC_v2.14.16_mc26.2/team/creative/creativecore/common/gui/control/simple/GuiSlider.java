package team.creative.creativecore.common.gui.control.simple;

import team.creative.creativecore.common.gui.GuiControl;
import team.creative.creativecore.common.gui.GuiControlDistHandler;
import team.creative.creativecore.common.gui.GuiLayer;
import team.creative.creativecore.common.gui.IGuiParent;
import team.creative.creativecore.common.gui.manager.GuiManager;
import team.creative.creativecore.common.gui.manager.GuiManagerDist;
import team.creative.creativecore.common.gui.parser.DoubleValueParser;
import team.creative.creativecore.common.util.math.geo.Rect;

public class GuiSlider extends GuiControl implements IGuiParent {
   public GuiSlider(IGuiParent parent, String name, double value, double min, double max) {
      this(parent, name, value, min, max, DoubleValueParser.NONE);
   }

   public GuiSlider(IGuiParent parent, String name, double value, double min, double max, DoubleValueParser parser) {
      super(parent, name);
      if (this.dist() != null) {
         this.dist().setBounds(min, max, false);
         this.dist().setParser(parser);
         this.dist().setValue(value, false);
      }
   }

   public GuiSlider.GuiSliderDist dist() {
      return (GuiSlider.GuiSliderDist)super.dist();
   }

   public String getTextByValue() {
      return this.dist() != null ? this.dist().getTextByValue() : "";
   }

   public String getTextfieldValue() {
      return this.dist() != null ? this.dist().getTextfieldValue() : "";
   }

   public double getPercentage() {
      return this.dist() != null ? this.dist().getPercentage() : 0.0;
   }

   public void closeTextField() {
      if (this.dist() != null) {
         this.dist().closeTextField();
      }
   }

   public void setMaxValue(double maxValue) {
      if (this.dist() != null) {
         this.dist().setMaxValue(maxValue);
      }
   }

   public void setMinValue(double minValue) {
      if (this.dist() != null) {
         this.dist().setMinValue(minValue);
      }
   }

   public void setValue(double value) {
      if (this.dist() != null) {
         this.dist().setValue(value, true);
      }
   }

   public double getValue() {
      return this.dist() != null ? this.dist().getValue() : 0.0;
   }

   public double getMinValue() {
      return this.dist() != null ? this.dist().getMinValue() : 0.0;
   }

   public double getMaxValue() {
      return this.dist() != null ? this.dist().getMaxValue() : 1.0;
   }

   public GuiSlider setSliderSize(int size) {
      if (this.dist() != null) {
         this.dist().setSliderSize(size);
      }

      return this;
   }

   public GuiSlider setMinSlider(GuiSlider slider) {
      if (this.dist() != null) {
         this.dist().setMinSlider(slider);
      }

      return this;
   }

   public GuiSlider setMaxSlider(GuiSlider slider) {
      if (this.dist() != null) {
         this.dist().setMaxSlider(slider);
      }

      return this;
   }

   @Override
   public boolean isContainer() {
      return this.getParent().isContainer();
   }

   @Override
   public void closeTopLayer() {
      this.getParent().closeTopLayer();
   }

   @Override
   public Rect toLayerRect(GuiControl control, Rect rect) {
      return this.getParent().toLayerRect(this, rect);
   }

   @Override
   public Rect toScreenRect(GuiControl control, Rect rect) {
      return this.getParent().toScreenRect(this, rect);
   }

   @Override
   public void init() {
   }

   @Override
   public void closed() {
   }

   @Override
   public void tick() {
   }

   @Override
   public void closeLayer(GuiLayer layer) {
      this.getParent().closeLayer(layer);
   }

   @Override
   public GuiControlDistHandler createDist(GuiControl control) {
      return this.getParent().createDist(control);
   }

   @Override
   public <T extends GuiManagerDist> T createDist(GuiManager<T> manager) {
      return this.getParent().createDist(manager);
   }

   public interface GuiSliderDist extends GuiControlDistHandler {
      void setParser(DoubleValueParser var1);

      String getTextByValue();

      String getTextfieldValue();

      double getPercentage();

      void closeTextField();

      void setBounds(double var1, double var3, boolean var5);

      void setMaxValue(double var1);

      void setMinValue(double var1);

      void setValue(double var1, boolean var3);

      double getValue();

      double getMinValue();

      double getMaxValue();

      void setSliderSize(int var1);

      void setMinSlider(GuiSlider var1);

      void setMaxSlider(GuiSlider var1);
   }
}
