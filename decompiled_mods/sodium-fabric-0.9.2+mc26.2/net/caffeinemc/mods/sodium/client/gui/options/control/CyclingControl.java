package net.caffeinemc.mods.sodium.client.gui.options.control;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.caffeinemc.mods.sodium.client.config.structure.EnumOption;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.Validate;

public class CyclingControl<T extends Enum<T>> implements Control {
   private final EnumOption<T> option;

   public CyclingControl(EnumOption<T> option, Class<T> enumType) {
      T[] universe = enumType.getEnumConstants();
      Validate.notEmpty(universe, "The enum universe must contain at least one item", new Object[0]);
      this.option = option;
   }

   @Override
   public Option getOption() {
      return this.option;
   }

   @Override
   public ControlElement createElement(Screen screen, AbstractOptionList list, Dim2i dim, ColorTheme theme) {
      return new CyclingControl.CyclingControlElement<>(list, this.option, dim, theme);
   }

   @Override
   public int getMaxWidth() {
      return 70;
   }

   private static class CyclingControlElement<T extends Enum<T>> extends StatefulControlElement {
      private final EnumOption<T> option;
      private final T[] baseValues;

      public CyclingControlElement(AbstractOptionList list, EnumOption<T> option, Dim2i dim, ColorTheme theme) {
         super(list, dim, theme);
         this.option = option;
         this.baseValues = option.enumClass.getEnumConstants();
      }

      public EnumOption<T> getOption() {
         return this.option;
      }

      @Override
      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         super.extractRenderState(graphics, mouseX, mouseY, delta);
         if (!this.option.shouldHideControl() && !this.isResetOverlayActive()) {
            T value = this.option.getValidatedValue();
            Component name = this.option.getElementName(value);
            int strWidth = this.getStringWidth(name);
            this.drawString(graphics, name, this.getLimitX() - strWidth - 6, this.getCenterY() + -4, -1);
            if (this.isHovered()) {
               graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
         }
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (super.mouseClicked(event, doubleClick)) {
            return true;
         } else if (this.isResetOverlayActive()) {
            return false;
         } else if (this.option.isEnabled() && event.button() == 0 && this.isMouseOver(event.x(), event.y())) {
            this.cycleControl(Minecraft.getInstance().hasShiftDown());
            return true;
         } else {
            return false;
         }
      }

      public boolean keyPressed(KeyEvent event) {
         if (!this.isFocused()) {
            return false;
         } else if (event.isSelection()) {
            this.cycleControl(Minecraft.getInstance().hasShiftDown());
            return true;
         } else {
            return false;
         }
      }

      private void cycleControl(boolean reverse) {
         this.playClickSound();
         T currentValue = this.option.getValidatedValue();
         int startIndex = 0;

         while (startIndex < this.baseValues.length && this.baseValues[startIndex] != currentValue) {
            startIndex++;
         }

         int currentIndex = startIndex;

         do {
            if (reverse) {
               currentIndex = (currentIndex + this.baseValues.length - 1) % this.baseValues.length;
            } else {
               currentIndex = (currentIndex + 1) % this.baseValues.length;
            }

            currentValue = this.baseValues[currentIndex];
         } while (!this.option.isValueAllowed(currentValue));

         this.option.modifyValue(currentValue);
      }
   }
}
