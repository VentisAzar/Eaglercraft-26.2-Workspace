package dev.isxander.yacl3.gui.controllers.slider;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
import dev.isxander.yacl3.gui.utils.KeyUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class SliderControllerElement extends ControllerWidget<ISliderController<?>> {
   private final double min;
   private final double max;
   private final double interval;
   private float interpolation;
   private Dimension<Integer> sliderBounds;
   private boolean mouseDown = false;

   public SliderControllerElement(ISliderController<?> option, YACLScreen screen, Dimension<Integer> dim, double min, double max, double interval) {
      super(option, screen, dim);
      this.min = min;
      this.max = max;
      this.interval = interval;
      this.setDimension(dim);
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      super.extractRenderState(graphics, mouseX, mouseY, a);
      this.calculateInterpolation();
   }

   @Override
   protected void extractHoveredControl(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      graphics.fill(this.sliderBounds.x(), this.sliderBounds.centerY() - 1, this.sliderBounds.xLimit(), this.sliderBounds.centerY(), -1);
      graphics.fill(this.sliderBounds.x() + 1, this.sliderBounds.centerY(), this.sliderBounds.xLimit() + 1, this.sliderBounds.centerY() + 1, -12566464);
      graphics.fill(
         this.getThumbX() - this.getThumbWidth() / 2 + 1,
         this.sliderBounds.y() + 1,
         this.getThumbX() + this.getThumbWidth() / 2 + 1,
         this.sliderBounds.yLimit() + 1,
         -12566464
      );
      graphics.fill(
         this.getThumbX() - this.getThumbWidth() / 2, this.sliderBounds.y(), this.getThumbX() + this.getThumbWidth() / 2, this.sliderBounds.yLimit(), -1
      );
      if (this.isHoveredSliderBounds(mouseX, mouseY)) {
         graphics.requestCursor(this.isAvailable() ? CursorTypes.RESIZE_EW : CursorTypes.NOT_ALLOWED);
      }
   }

   @Override
   protected void extractValueText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      graphics.pose().pushMatrix();
      if (this.isHovered()) {
         graphics.pose().translate(-(this.sliderBounds.width() + 6 + this.getThumbWidth() / 2.0F), 0.0F);
      }

      super.extractValueText(graphics, mouseX, mouseY, a);
      graphics.pose().popMatrix();
   }

   public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
      if (this.isAvailable() && event.button() == 0 && this.isHoveredSliderBounds(event.x(), event.y())) {
         this.mouseDown = true;
         this.setValueFromMouse(event.x());
         return true;
      } else {
         return false;
      }
   }

   private boolean isHoveredSliderBounds(double mouseX, double mouseY) {
      return this.sliderBounds.isPointInside((int)mouseX, (int)mouseY);
   }

   public boolean mouseDragged(@NonNull MouseButtonEvent event, double dx, double dy) {
      if (this.isAvailable() && event.button() == 0 && this.mouseDown) {
         this.setValueFromMouse(event.x());
         return true;
      } else {
         return false;
      }
   }

   public void incrementValue(double amount) {
      this.control.setPendingValue(Mth.clamp(this.control.pendingValue() + this.interval * amount, this.min, this.max));
      this.calculateInterpolation();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      if (this.isAvailable() && this.isMouseOver(mouseX, mouseY) && (KeyUtils.hasShiftDown() || KeyUtils.hasControlDown())) {
         this.incrementValue(vertical);
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseReleased(@NonNull MouseButtonEvent event) {
      if (this.isAvailable() && this.mouseDown) {
         this.playDownSound();
      }

      this.mouseDown = false;
      return super.mouseReleased(event);
   }

   public boolean keyPressed(@NonNull KeyEvent event) {
      if (!this.focused) {
         return false;
      }

      switch (event.key()) {
         case 262:
            this.incrementValue(1.0);
            break;
         case 263:
            this.incrementValue(-1.0);
            break;
         default:
            return false;
      }

      return true;
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return super.isMouseOver(mouseX, mouseY) || this.mouseDown;
   }

   protected void setValueFromMouse(double mouseX) {
      double value = (mouseX - this.sliderBounds.x().intValue()) / this.sliderBounds.width().intValue() * this.control.range();
      this.control.setPendingValue(this.roundToInterval(value));
      this.calculateInterpolation();
   }

   protected double roundToInterval(double value) {
      return Mth.clamp(this.min + this.interval * Math.round(value / this.interval), this.min, this.max);
   }

   @Override
   protected int getHoveredControlWidth() {
      return this.sliderBounds.width() + this.getUnhoveredControlWidth() + 6 + this.getThumbWidth() / 2;
   }

   protected void calculateInterpolation() {
      this.interpolation = Mth.clamp((float)((this.control.pendingValue() - this.control.min()) * 1.0 / this.control.range()), 0.0F, 1.0F);
   }

   @Override
   public void setDimension(Dimension<Integer> dim) {
      super.setDimension(dim);
      int trackWidth = dim.width() / 3;
      if (this.optionNameString.isEmpty()) {
         trackWidth = dim.width() / 2;
      }

      this.sliderBounds = Dimension.ofInt(dim.xLimit() - this.getXPadding() - this.getThumbWidth() / 2 - trackWidth, dim.centerY() - 5, trackWidth, 10);
   }

   protected int getThumbX() {
      return (int)(this.sliderBounds.x().intValue() + this.sliderBounds.width().intValue() * this.interpolation);
   }

   protected int getThumbWidth() {
      return 4;
   }
}
