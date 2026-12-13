package net.caffeinemc.mods.sodium.client.gui.options.control;

import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.gui.widgets.AbstractWidget;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import org.jspecify.annotations.Nullable;

public abstract class ControlElement extends AbstractWidget {
   protected final AbstractOptionList list;
   protected final ColorTheme theme;

   public ControlElement(AbstractOptionList list, Dim2i dim, ColorTheme theme) {
      super(dim);
      this.list = list;
      this.theme = theme;
   }

   public abstract Option getOption();

   public int getContentWidth() {
      return this.getOption().getControl().getMaxWidth();
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      String name = this.getOption().getName().getString();
      if (this.getOption().isEnabled() && this.getOption().hasChanged()) {
         name = name + " *";
      }

      String var7 = this.truncateLabelToFit(name);
      String label;
      if (this.getOption().isEnabled()) {
         if (this.getOption().hasChanged()) {
            label = ChatFormatting.ITALIC + var7;
         } else {
            label = ChatFormatting.WHITE + var7;
         }
      } else {
         label = "" + ChatFormatting.GRAY + ChatFormatting.STRIKETHROUGH + var7;
      }

      this.hovered = this.isMouseOver(mouseX, mouseY);
      this.drawRect(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY(), this.hovered ? -536870912 : 1073741824);
      this.drawString(graphics, label, this.getX() + 6, this.getCenterY() + -4, -1);
      if (this.isFocused()) {
         this.drawBorder(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY(), -1);
      }
   }

   protected MutableComponent formatDisabledControlValue(Component value) {
      return value.copy().withStyle(Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true));
   }

   protected String truncateLabelToFit(String name) {
      return this.truncateTextToFit(name, this.getWidth() - this.getContentWidth() - 20);
   }

   @Override
   public int getY() {
      return super.getY() - this.list.getScrollAmount();
   }

   @Override
   public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent event) {
      return !this.getOption().isEnabled() ? null : super.nextFocusPath(event);
   }
}
