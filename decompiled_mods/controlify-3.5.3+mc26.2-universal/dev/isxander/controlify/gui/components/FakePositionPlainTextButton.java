package dev.isxander.controlify.gui.components;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

public class FakePositionPlainTextButton extends PlainTextButton {
   private ScreenRectangle fakePosition;

   public FakePositionPlainTextButton(int x, int y, int width, int height, Component content, OnPress empty, Font font) {
      super(x, y, width, height, content, empty, font);
   }

   public FakePositionPlainTextButton(Component text, Font font, int x, int y, OnPress onPress) {
      this(x, y, font.width(text.getVisualOrderText()), 9, text, onPress, font);
   }

   public void setFakePosition(ScreenRectangle fakePosition) {
      this.fakePosition = fakePosition;
   }

   @NotNull
   public ScreenRectangle getRectangle() {
      return this.isFocused() ? super.getRectangle() : this.fakePosition;
   }
}
