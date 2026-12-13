package net.caffeinemc.mods.sodium.client.gui.widgets;

import net.caffeinemc.mods.sodium.client.gui.ButtonTheme;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class FlatButtonWidget extends AbstractWidget implements Renderable {
   public static final ButtonTheme DEFAULT_THEME = new ButtonTheme(-1, -1, -5592406, -536870912, -1879048192, 1073741824);
   private final Runnable action;
   private final boolean drawBackground;
   private final boolean drawFrame;
   private final boolean leftAlign;
   private final ButtonTheme theme;
   private final Component label;
   private boolean selected;
   private boolean enabled = true;
   private boolean visible = true;

   public FlatButtonWidget(Dim2i dim, Component label, Runnable action, boolean drawBackground, boolean drawFrame, boolean leftAlign, ButtonTheme theme) {
      super(dim);
      this.label = label;
      this.action = action;
      this.drawBackground = drawBackground;
      this.drawFrame = drawFrame;
      this.leftAlign = leftAlign;
      this.theme = theme;
   }

   public FlatButtonWidget(Dim2i dim, Component label, Runnable action, boolean drawBackground, boolean leftAlign, ButtonTheme theme) {
      this(dim, label, action, drawBackground, !drawBackground, leftAlign, theme);
   }

   public FlatButtonWidget(Dim2i dim, Component label, Runnable action, boolean drawBackground, boolean leftAlign) {
      this(dim, label, action, drawBackground, leftAlign, DEFAULT_THEME);
   }

   public FlatButtonWidget(Dim2i dim, Component label, Runnable action, boolean drawBackground, boolean drawFrame, boolean leftAlign) {
      this(dim, label, action, drawBackground, drawFrame, leftAlign, DEFAULT_THEME);
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (this.visible) {
         this.hovered = this.isMouseOver(mouseX, mouseY);
         int backgroundColor = this.enabled ? (this.hovered ? this.theme.bgHighlight : this.theme.bgDefault) : this.theme.bgInactive;
         int textColor = this.getTextColor();
         if (this.drawBackground) {
            this.drawRect(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY(), backgroundColor);
         }

         if (this.label != null) {
            Component rendered = this.getRenderedLabel();
            int strWidth = this.font.width(rendered);
            this.drawString(graphics, rendered, this.leftAlign ? this.getX() + 8 : this.getCenterX() - strWidth / 2, this.getCenterY() - 9 / 2, textColor);
         }

         if (this.enabled && this.selected) {
            this.drawRect(graphics, this.getX(), this.getLimitY() - 1, this.getLimitX(), this.getLimitY(), -7019309);
         }

         if (this.drawFrame || this.enabled && this.isFocused()) {
            this.drawBorder(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY(), -2147418130);
         }
      }
   }

   protected int getTextColor() {
      return this.enabled ? this.theme.themeLighter : this.theme.themeDarker;
   }

   protected Component getRenderedLabel() {
      return this.label;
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

   protected void doAction() {
      this.action.run();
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

   public boolean isVisible() {
      return this.visible;
   }

   public boolean isEnabled() {
      return this.enabled;
   }
}
