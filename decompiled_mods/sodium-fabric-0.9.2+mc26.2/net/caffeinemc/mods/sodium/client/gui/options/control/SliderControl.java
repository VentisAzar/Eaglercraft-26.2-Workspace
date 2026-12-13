package net.caffeinemc.mods.sodium.client.gui.options.control;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.caffeinemc.mods.sodium.api.config.option.SteppedValidator;
import net.caffeinemc.mods.sodium.client.config.structure.IntegerOption;
import net.caffeinemc.mods.sodium.client.config.structure.StatefulOption;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SliderControl implements Control {
   private final IntegerOption option;

   public SliderControl(IntegerOption option) {
      this.option = option;
   }

   @Override
   public ControlElement createElement(Screen screen, AbstractOptionList list, Dim2i dim, ColorTheme theme) {
      return new SliderControl.SliderControlElement(list, this.option, dim, theme);
   }

   public StatefulOption<Integer> getOption() {
      return this.option;
   }

   @Override
   public int getMaxWidth() {
      throw new UnsupportedOperationException("Not implemented");
   }

   static class SliderControlElement extends StatefulControlElement {
      private static final int THUMB_WIDTH = 2;
      private static final int TRACK_HEIGHT = 1;
      private final IntegerOption option;
      private double thumbPosition;
      private boolean sliderHeld;
      private int contentWidth;

      public SliderControlElement(AbstractOptionList list, IntegerOption option, Dim2i dim, ColorTheme theme) {
         super(list, dim, theme);
         this.option = option;
         this.thumbPosition = this.getThumbPositionForValue(option.getValidatedValue());
         this.sliderHeld = false;
      }

      public IntegerOption getOption() {
         return this.option;
      }

      @Override
      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         int sliderX = this.getSliderX();
         int sliderY = this.getSliderY();
         int sliderWidth = 90;
         int sliderHeight = 10;
         Integer value = this.option.getValidatedValue();
         boolean isEnabled = this.option.isEnabled();
         Component label = this.option.formatValue(value);
         if (!isEnabled) {
            label = this.formatDisabledControlValue(label);
         }

         int labelWidth = this.font.width(label);
         super.extractRenderState(graphics, mouseX, mouseY, delta);
         if (!this.option.shouldHideControl() && !this.isResetOverlayActive()) {
            boolean drawSlider = isEnabled && (this.hovered || this.isFocused());
            if (drawSlider) {
               this.contentWidth = sliderWidth + labelWidth;
            } else {
               this.contentWidth = labelWidth;
            }

            if (drawSlider) {
               this.thumbPosition = this.getThumbPositionForValue(value);
               int thumbX = (int)(sliderX + this.thumbPosition * sliderWidth - 2.0);
               int trackY = (int)(sliderY + sliderHeight / 2.0F - 0.5);
               this.drawRect(graphics, sliderX, trackY, sliderX + sliderWidth, trackY + 1, this.theme.themeLighter);
               this.drawRect(graphics, thumbX, sliderY, thumbX + 4, sliderY + sliderHeight, -1);
               this.drawString(graphics, label, sliderX - labelWidth - 6, sliderY + sliderHeight / 2 + -4, -1);
            } else {
               this.drawString(graphics, label, sliderX + sliderWidth - labelWidth, sliderY + sliderHeight / 2 + -4, -1);
            }

            if (this.isMouseOverSlider(mouseX, mouseY)) {
               graphics.requestCursor(this.sliderHeld ? CursorTypes.RESIZE_EW : CursorTypes.POINTING_HAND);
            }
         }
      }

      public int getSliderX() {
         return this.getLimitX() - 90 - 6;
      }

      public int getSliderY() {
         return this.getCenterY() - 5;
      }

      public boolean isMouseOverSlider(double mouseX, double mouseY) {
         return mouseX >= this.getSliderX() && mouseX < this.getSliderX() + 90 && mouseY >= this.getSliderY() && mouseY < this.getSliderY() + 10;
      }

      @Override
      public int getContentWidth() {
         return this.contentWidth;
      }

      public double getThumbPositionForValue(int value) {
         SteppedValidator range = this.option.getSteppedValidator();
         int min = range.min();
         int max = range.max();
         return Mth.clamp((double)(value - min) / (max - min), 0.0, 1.0);
      }

      private int getValueForThumbPosition() {
         SteppedValidator range = this.option.getSteppedValidator();
         int step = range.step();
         int min = range.min();
         int max = range.max();
         return min + step * (int)Math.round(this.thumbPosition * (max - min) / step);
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         this.sliderHeld = false;
         if (super.mouseClicked(event, doubleClick)) {
            return true;
         }

         if (this.isResetOverlayActive()) {
            return false;
         }

         if (this.option.isEnabled() && event.button() == 0 && this.isMouseOver(event.x(), event.y())) {
            if (this.isMouseOverSlider(event.x(), event.y())) {
               this.setValueFromMouse(event.x());
               this.sliderHeld = true;
            }

            return true;
         } else {
            return false;
         }
      }

      public boolean mouseReleased(MouseButtonEvent event) {
         if (this.option.isEnabled() && event.button() == 0 && this.sliderHeld) {
            this.sliderHeld = false;
            this.playClickSound();
            return true;
         } else {
            return false;
         }
      }

      public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
         if (this.option.isEnabled() && event.button() == 0) {
            if (this.sliderHeld) {
               this.setValueFromMouse(event.x());
            }

            return true;
         } else {
            return false;
         }
      }

      private void setValueFromMouse(double d) {
         this.setValue(Mth.clamp((d - this.getSliderX()) / 90.0, 0.0, 1.0));
      }

      public void setValue(double newThumbPosition) {
         this.thumbPosition = newThumbPosition;
         this.option.modifyValue(this.getValueForThumbPosition());
      }

      public boolean keyPressed(KeyEvent event) {
         if (!this.isFocused()) {
            return false;
         }

         SteppedValidator range = this.option.getSteppedValidator();
         boolean isLeft = event.isLeft();
         boolean isRight = event.isRight();
         if (!isLeft && !isRight) {
            return false;
         }

         Integer validatedValue = this.option.getValidatedValue();
         int step = range.step();
         if (isLeft) {
            validatedValue = validatedValue - step;
         } else {
            validatedValue = validatedValue + step;
         }

         this.option.modifyValue(validatedValue);
         this.option.getValidatedValue();
         return true;
      }
   }
}
