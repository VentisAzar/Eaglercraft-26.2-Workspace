package net.caffeinemc.mods.sodium.client.gui.options.control;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.config.structure.ExternalButtonOption;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public class ExternalButtonControl implements Control {
   public static final Component BASE_BUTTON_TEXT = Component.translatable("sodium.options.open_external_page_button");
   public static final String EXTERNAL_PAGE_PREFIX = "▶ ";
   private final ExternalButtonOption option;
   private final Consumer<Screen> currentScreenConsumer;

   public ExternalButtonControl(ExternalButtonOption option, Consumer<Screen> currentScreenConsumer) {
      this.option = option;
      this.currentScreenConsumer = currentScreenConsumer;
   }

   @Override
   public Option getOption() {
      return this.option;
   }

   @Override
   public ControlElement createElement(Screen screen, AbstractOptionList list, Dim2i dim, ColorTheme theme) {
      return new ExternalButtonControl.ExternalButtonControlElement(screen, list, dim, this.option, this.currentScreenConsumer, theme);
   }

   @Override
   public int getMaxWidth() {
      return 65;
   }

   public static Component formatExternalButtonText(boolean enabled, ColorTheme theme) {
      if (enabled) {
         MutableComponent enabledText = Component.empty();
         enabledText.append(BASE_BUTTON_TEXT.copy().withStyle(ChatFormatting.UNDERLINE));
         enabledText.append(Component.literal(" >").copy().withStyle(Style.EMPTY.withColor(theme.theme)));
         return enabledText;
      } else {
         return BASE_BUTTON_TEXT.copy().withStyle(new ChatFormatting[]{ChatFormatting.STRIKETHROUGH, ChatFormatting.GRAY});
      }
   }

   private static class ExternalButtonControlElement extends ControlElement {
      private final Screen screen;
      private final ExternalButtonOption option;
      private final Consumer<Screen> currentScreenConsumer;

      public ExternalButtonControlElement(
         Screen screen, AbstractOptionList list, Dim2i dim, ExternalButtonOption option, Consumer<Screen> currentScreenConsumer, ColorTheme theme
      ) {
         super(list, dim, theme);
         this.screen = screen;
         this.option = option;
         this.currentScreenConsumer = currentScreenConsumer;
      }

      @Override
      public Option getOption() {
         return this.option;
      }

      @Override
      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         super.extractRenderState(graphics, mouseX, mouseY, delta);
         Component buttonText = ExternalButtonControl.formatExternalButtonText(this.option.isEnabled(), this.theme);
         this.drawString(graphics, buttonText, this.getLimitX() - 6 - this.font.width(buttonText), this.getCenterY() + -4, -1);
         if (this.isHovered()) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
         }
      }

      private void openScreen(Screen screen) {
         this.currentScreenConsumer.accept(screen);
      }

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (this.option.isEnabled() && event.button() == 0 && this.isMouseOver(event.x(), event.y())) {
            this.openScreen(this.screen);
            this.playClickSound();
            return true;
         } else {
            return false;
         }
      }

      public boolean keyPressed(KeyEvent event) {
         if (!this.isFocused()) {
            return false;
         } else if (event.isSelection()) {
            this.openScreen(this.screen);
            this.playClickSound();
            return true;
         } else {
            return false;
         }
      }
   }
}
