package dev.isxander.yacl3.gui.controllers;

import com.mojang.blaze3d.platform.cursor.CursorTypes;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.utils.GuiUtils;
import java.util.List;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiGraphicsExtractor.HoveredTextEffects;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public record LabelController(Option<Component> option) implements Controller<Component> {
   @Override
   public Component formatValue() {
      return this.option().pendingValue();
   }

   @Override
   public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension) {
      return new LabelController.LabelControllerElement(screen, widgetDimension);
   }

   public class LabelControllerElement extends AbstractWidget {
      private List<FormattedCharSequence> wrappedText;
      protected MultiLineLabel wrappedTooltip;
      protected boolean focused;
      protected final YACLScreen screen;

      public LabelControllerElement(YACLScreen screen, Dimension<Integer> dim) {
         super(dim);
         this.screen = screen;
         LabelController.this.option().addListener((opt, pending) -> this.updateTooltip());
         this.updateTooltip();
         this.updateText();
      }

      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
         this.updateText();
         int y = this.getDimension().y();
         ActiveTextCollector textCollector = graphics.textRenderer(HoveredTextEffects.TOOLTIP_AND_CURSOR);
         Style fallbackStyle = Style.EMPTY.withColor(LabelController.this.option().available() ? -1 : -6250336);

         for (FormattedCharSequence text : this.wrappedText) {
            textCollector.accept(this.getDimension().x() + this.getXPadding(), y + this.getYPadding(), GuiUtils.applyFallbackStyle(text, fallbackStyle));
            y += 9;
         }

         if (this.isFocused()) {
            graphics.fill(this.getDimension().x() - 1, this.getDimension().y() - 1, this.getDimension().xLimit() + 1, this.getDimension().y(), -1);
            graphics.fill(this.getDimension().x() - 1, this.getDimension().y() - 1, this.getDimension().x(), this.getDimension().yLimit() + 1, -1);
            graphics.fill(this.getDimension().x() - 1, this.getDimension().yLimit(), this.getDimension().xLimit() + 1, this.getDimension().yLimit() + 1, -1);
            graphics.fill(this.getDimension().xLimit(), this.getDimension().y() - 1, this.getDimension().xLimit() + 1, this.getDimension().yLimit() + 1, -1);
         }

         graphics.pose().pushMatrix();
         if (this.isMouseOver(mouseX, mouseY)) {
            Style style = this.getStyle(mouseX, mouseY);
            if (style != null && style.getClickEvent() != null) {
               graphics.requestCursor(CursorTypes.POINTING_HAND);
            }
         }

         graphics.pose().popMatrix();
      }

      public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
         if (!this.isMouseOver(event.x(), event.y())) {
            return false;
         }

         Style style = this.getStyle((int)event.x(), (int)event.y());
         return style == null ? false : false;
      }

      @Nullable
      protected Style getStyle(int mouseX, int mouseY) {
         if (!this.getDimension().isPointInside(mouseX, mouseY)) {
            return null;
         } else {
            int x = mouseX - this.getDimension().x() - this.getXPadding();
            int y = mouseY - this.getDimension().y() - this.getYPadding();
            int line = y / 9;
            if (x < 0 || x > this.getDimension().xLimit()) {
               return null;
            } else if (y < 0 || y > this.getDimension().yLimit()) {
               return null;
            } else {
               return line >= 0 && line < this.wrappedText.size() ? null : null;
            }
         }
      }

      private int getXPadding() {
         return 4;
      }

      private int getYPadding() {
         return 3;
      }

      private void updateText() {
         this.wrappedText = this.textRenderer.split(LabelController.this.formatValue(), this.getDimension().width() - this.getXPadding() * 2);
         this.setDimension(this.getDimension().withHeight(this.wrappedText.size() * 9 + this.getYPadding() * 2));
      }

      private void updateTooltip() {
         this.wrappedTooltip = MultiLineLabel.create(this.textRenderer, LabelController.this.option().tooltip(), this.screen.width / 3 * 2 - 10);
      }

      @Override
      public boolean matchesSearch(String query) {
         return LabelController.this.formatValue().getString().toLowerCase().contains(query.toLowerCase());
      }

      @Nullable
      public ComponentPath nextFocusPath(FocusNavigationEvent focusNavigationEvent) {
         if (!LabelController.this.option().available()) {
            return null;
         } else {
            return !this.isFocused() ? ComponentPath.leaf(this) : null;
         }
      }

      public boolean isFocused() {
         return this.focused;
      }

      public void setFocused(boolean focused) {
         this.focused = focused;
      }

      @Override
      public void updateNarration(NarrationElementOutput builder) {
         builder.add(NarratedElementType.TITLE, LabelController.this.formatValue());
      }

      @Override
      public NarrationPriority narrationPriority() {
         return NarrationPriority.FOCUSED;
      }
   }
}
