package dev.isxander.yacl3.gui;

import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Deprecated(forRemoval = true)
public class TextScaledButtonWidget extends TooltipButtonWidget {
   public float textScale;

   public TextScaledButtonWidget(Screen screen, int x, int y, int width, int height, float textScale, Component message, Component tooltip, OnPress onPress) {
      super(screen, x, y, width, height, message, tooltip, onPress);
      this.textScale = textScale;
   }

   public TextScaledButtonWidget(Screen screen, int x, int y, int width, int height, float textScale, Component message, OnPress onPress) {
      this(screen, x, y, width, height, textScale, message, null, onPress);
   }
}
