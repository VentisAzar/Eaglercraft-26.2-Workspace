package dev.isxander.yacl3.gui.controllers;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.controller.ValueFormatter;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jspecify.annotations.NonNull;

public class BooleanController implements Controller<Boolean> {
   public static final Function<Boolean, Component> ON_OFF_FORMATTER = state -> state ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
   public static final Function<Boolean, Component> TRUE_FALSE_FORMATTER = state -> state
      ? Component.translatable("yacl.control.boolean.true")
      : Component.translatable("yacl.control.boolean.false");
   public static final Function<Boolean, Component> YES_NO_FORMATTER = state -> state ? CommonComponents.GUI_YES : CommonComponents.GUI_NO;
   private final Option<Boolean> option;
   private final ValueFormatter<Boolean> valueFormatter;
   private final boolean coloured;

   public BooleanController(Option<Boolean> option) {
      this(option, ON_OFF_FORMATTER, false);
   }

   public BooleanController(Option<Boolean> option, boolean coloured) {
      this(option, ON_OFF_FORMATTER, coloured);
   }

   public BooleanController(Option<Boolean> option, Function<Boolean, Component> valueFormatter, boolean coloured) {
      this.option = option;
      this.valueFormatter = valueFormatter::apply;
      this.coloured = coloured;
   }

   @Internal
   public static BooleanController createInternal(Option<Boolean> option, ValueFormatter<Boolean> formatter, boolean coloured) {
      return new BooleanController(option, formatter::format, coloured);
   }

   @Override
   public Option<Boolean> option() {
      return this.option;
   }

   @Override
   public Component formatValue() {
      return this.valueFormatter.format(this.option().pendingValue());
   }

   public boolean coloured() {
      return this.coloured;
   }

   @Override
   public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
      return new BooleanController.BooleanControllerElement(this, screen, widgetDimension);
   }

   public static class BooleanControllerElement extends ControllerWidget<BooleanController> {
      public BooleanControllerElement(BooleanController control, YACLScreen screen, Dimension<Integer> dim) {
         super(control, screen, dim);
      }

      @Override
      protected void extractHoveredControl(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      }

      @Override
      protected void extractValueText(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         super.extractValueText(graphics, mouseX, mouseY, a);
         if (this.hovered) {
            graphics.requestCursor(this.isAvailable() ? CursorTypes.POINTING_HAND : CursorTypes.NOT_ALLOWED);
         }
      }

      public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
         if (this.isMouseOver(event.x(), event.y()) && this.isAvailable()) {
            this.toggleSetting();
            return true;
         } else {
            return false;
         }
      }

      @Override
      protected int getHoveredControlWidth() {
         return this.getUnhoveredControlWidth();
      }

      public void toggleSetting() {
         this.control.option().requestSet(!this.control.option().pendingValue());
         this.playDownSound();
      }

      @Override
      protected Component getValueText() {
         return (Component)(this.control.coloured()
            ? super.getValueText().copy().withStyle(this.control.option().pendingValue() ? ChatFormatting.GREEN : ChatFormatting.RED)
            : super.getValueText());
      }

      public boolean keyPressed(@NonNull KeyEvent event) {
         if (!this.isFocused()) {
            return false;
         }

         if (event.key() != 257 && event.key() != 32 && event.key() != 335) {
            return false;
         }

         this.toggleSetting();
         return true;
      }
   }
}
