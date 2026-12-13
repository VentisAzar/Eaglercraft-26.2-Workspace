package net.caffeinemc.mods.sodium.client.gui.prompt;

import java.util.List;
import net.caffeinemc.mods.sodium.client.gui.ButtonTheme;
import net.caffeinemc.mods.sodium.client.gui.widgets.AbstractWidget;
import net.caffeinemc.mods.sodium.client.gui.widgets.FlatButtonWidget;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.NonNull;

public class ScreenPrompt implements GuiEventListener, Renderable {
   public static final int PROMPT_WIDTH = 320;
   public static final int PROMPT_HEIGHT = 190;
   private static final int BUTTON_MARGIN = 4;
   private static final int CLOSE_BUTTON_WIDTH = 80;
   private static final int ACTION_BUTTON_WIDTH = 110;
   private static final ButtonTheme PROMPT_THEME = new ButtonTheme(-1, -1, -1, -13027015, -13948117, -13948117);
   private final ScreenPromptable parent;
   private final List<FormattedText> text;
   private final ScreenPrompt.Action action;
   private FlatButtonWidget closeButton;
   private FlatButtonWidget actionButton;
   private final int width;
   private final int height;

   public ScreenPrompt(ScreenPromptable parent, List<FormattedText> text, int width, int height, ScreenPrompt.Action action) {
      this.parent = parent;
      this.text = text;
      this.width = width;
      this.height = height;
      this.action = action;
   }

   public void init() {
      Dim2i parentDimensions = this.parent.getDimensions();
      int boxX = parentDimensions.getCenterX() - this.width / 2;
      int boxY = parentDimensions.getCenterY() - this.height / 2;
      int buttonY = boxY + this.height - 20 - 4;
      int closeX = boxX + this.width - 80 - 4;
      int actionX = closeX - 110 - 4;
      this.closeButton = new FlatButtonWidget(new Dim2i(closeX, buttonY, 80, 20), Component.literal("Close"), this::close, true, false, PROMPT_THEME);
      this.actionButton = new FlatButtonWidget(new Dim2i(actionX, buttonY, 110, 20), this.action.label, this::runAction, true, false, PROMPT_THEME);
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      Dim2i parentDimensions = this.parent.getDimensions();
      graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), 1879640329);
      int boxX = parentDimensions.getCenterX() - this.width / 2;
      int boxY = parentDimensions.getCenterY() - this.height / 2;
      graphics.fill(boxX, boxY, boxX + this.width, boxY + this.height, -15263977);
      graphics.outline(boxX, boxY, this.width, this.height, -15592942);
      int textX = boxX + 5;
      int textY = boxY + 5;
      int textMaxWidth = this.width - 10;
      Font font = Minecraft.getInstance().font;

      for (FormattedText paragraph : this.text) {
         for (FormattedCharSequence line : font.split(paragraph, textMaxWidth)) {
            graphics.text(font, line, textX, textY, -1, true);
            textY += 9 + 2;
         }

         textY += 8;
      }

      for (AbstractWidget button : this.getWidgets()) {
         button.extractRenderState(graphics, mouseX, mouseY, delta);
      }
   }

   public @NonNull List<AbstractWidget> getWidgets() {
      return List.of(this.actionButton, this.closeButton);
   }

   public void setFocused(boolean focused) {
      if (focused) {
         this.parent.setPrompt(this);
      } else {
         this.parent.setPrompt(null);
      }
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      for (AbstractWidget widget : this.getWidgets()) {
         if (widget.mouseClicked(event, doubleClick)) {
            return true;
         }
      }

      return false;
   }

   public boolean keyPressed(KeyEvent event) {
      if (event.isEscape()) {
         this.close();
         return true;
      } else {
         return super.keyPressed(event);
      }
   }

   public boolean isFocused() {
      return this.parent.getPrompt() == this;
   }

   private void close() {
      this.parent.setPrompt(null);
   }

   private void runAction() {
      this.action.runnable.run();
      this.close();
   }

   public record Action(Component label, Runnable runnable) {
   }
}
