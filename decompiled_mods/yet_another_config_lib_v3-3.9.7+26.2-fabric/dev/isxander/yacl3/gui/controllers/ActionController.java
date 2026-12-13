package dev.isxander.yacl3.gui.controllers;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.isxander.yacl3.api.ButtonOption;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.NonNull;

public class ActionController implements Controller<BiConsumer<YACLScreen, ButtonOption>> {
   public static final Component DEFAULT_TEXT = Component.translatable("yacl.control.action.execute");
   private final ButtonOption option;
   private final Component text;

   public ActionController(ButtonOption option) {
      this(option, DEFAULT_TEXT);
   }

   public ActionController(ButtonOption option, Component text) {
      this.option = option;
      this.text = text;
   }

   public ButtonOption option() {
      return this.option;
   }

   @Override
   public Component formatValue() {
      return this.text;
   }

   @Override
   public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
      return new ActionController.ActionControllerElement(this, screen, widgetDimension);
   }

   public static class ActionControllerElement extends ControllerWidget<ActionController> {
      private final String buttonString;

      public ActionControllerElement(ActionController control, YACLScreen screen, Dimension<Integer> dim) {
         super(control, screen, dim);
         this.buttonString = control.formatValue().getString().toLowerCase();
      }

      public void executeAction() {
         this.playDownSound();
         this.control.option().action().accept(this.screen, this.control.option());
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
            this.executeAction();
            return true;
         } else {
            return false;
         }
      }

      public boolean keyPressed(@NonNull KeyEvent event) {
         if (!this.focused) {
            return false;
         }

         if (event.key() != 257 && event.key() != 32 && event.key() != 335) {
            return false;
         }

         this.executeAction();
         return true;
      }

      @Override
      protected int getHoveredControlWidth() {
         return this.getUnhoveredControlWidth();
      }

      @Override
      public boolean canReset() {
         return false;
      }

      @Override
      public boolean matchesSearch(String query) {
         return super.matchesSearch(query) || this.buttonString.contains(query);
      }
   }
}
