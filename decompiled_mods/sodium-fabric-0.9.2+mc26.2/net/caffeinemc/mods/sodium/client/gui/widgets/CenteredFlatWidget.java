package net.caffeinemc.mods.sodium.client.gui.widgets;

import net.caffeinemc.mods.sodium.client.gui.ButtonTheme;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public abstract class CenteredFlatWidget extends AbstractWidget {
   private final boolean isSelectable;
   private final ButtonTheme theme;
   private boolean selected;
   private boolean enabled = true;
   private boolean visible = true;
   private final Component label;
   private final Component subtitle;

   public CenteredFlatWidget(Dim2i dim, Component label, Component subtitle, boolean isSelectable, ColorTheme theme) {
      super(dim);
      this.label = label;
      this.subtitle = subtitle;
      this.isSelectable = isSelectable;
      this.theme = new ButtonTheme(theme, 150994943, -1879048192, 1073741824);
   }

   public CenteredFlatWidget(Dim2i dim, Component label, boolean isSelectable, ColorTheme theme) {
      this(dim, label, null, isSelectable, theme);
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (this.visible) {
         this.hovered = this.isMouseOver(mouseX, mouseY);
         int backgroundColor = this.hovered ? this.theme.bgHighlight : (this.selected ? this.theme.bgDefault : this.theme.bgInactive);
         int textColor = !this.selected && this.isSelectable ? (this.hovered ? this.theme.theme : this.theme.themeDarker) : this.theme.themeLighter;
         int x1 = this.getX();
         int y1 = this.getY();
         int x2 = this.getLimitX();
         int y2 = this.getLimitY();
         if (this.isSelectable) {
            this.drawRect(graphics, x1, y1, x2, y2, backgroundColor);
         }

         if (this.selected) {
            this.drawRect(graphics, x2 - 3, y1, x2, y2, this.theme.themeLighter);
         }

         int textOffset = this.renderIcon(graphics, textColor);
         if (this.subtitle == null) {
            this.drawString(
               graphics, this.truncateToFitWidth(this.label, textOffset), x1 + textOffset, (int)Math.ceil(y1 + (this.getTextBoxHeight() - 9) * 0.5F), textColor
            );
         } else {
            float center = y1 + this.getTextBoxHeight() * 0.5F;
            this.drawString(graphics, this.truncateToFitWidth(this.label, textOffset), x1 + textOffset, (int)Math.ceil(center - (9.0F + 1.0F)), textColor);
            this.drawString(graphics, this.truncateToFitWidth(this.subtitle, textOffset), x1 + textOffset, (int)Math.ceil(center + 1.0F), textColor);
         }

         if (this.enabled && this.isFocused()) {
            this.drawBorder(graphics, x1, y1, x2, y2, -2147418130);
         }
      }
   }

   protected int getTextBoxHeight() {
      return this.getHeight();
   }

   protected int renderIcon(GuiGraphicsExtractor graphics, int textColor) {
      return 8;
   }

   private String truncateToFitWidth(Component text, int iconOffset) {
      return this.truncateTextToFit(text.getString(), this.getWidth() - 14 - iconOffset);
   }

   public void setSelected(boolean selected) {
      this.selected = selected;
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (this.enabled && this.visible) {
         if (event.button() == 0 && this.isMouseOver(event.x(), event.y())) {
            this.doAction();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean keyPressed(KeyEvent event) {
      if (!this.isFocused()) {
         return false;
      } else if (event.isSelection()) {
         this.doAction();
         return true;
      } else {
         return false;
      }
   }

   abstract void onAction();

   private void doAction() {
      this.onAction();
      this.playClickSound();
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   @Override
   public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent event) {
      return this.enabled && this.visible ? super.nextFocusPath(event) : null;
   }
}
