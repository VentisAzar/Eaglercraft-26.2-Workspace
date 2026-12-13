package com.mr_toad.lib.api.client.screen.ex.widget;

import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

@Environment(EnvType.CLIENT)
public class WidgetSelectionList extends ExObjectSelectionList<WidgetSelectionList.Entry> {
   public WidgetSelectionList(Minecraft minecraft, int w, int h, int y, int ih) {
      super(minecraft, w, h, y, ih);
   }

   public int getRowWidth() {
      return this.width - 20;
   }

   protected int scrollBarX() {
      return super.scrollBarX() + 30;
   }

   @Override
   public Optional<WidgetSelectionList.Entry> getEntryAt(double mx, double my) {
      return this.children().stream().filter(entry -> entry.isMouseOver(mx, my)).findFirst();
   }

   protected void extractSelection(@NonNull GuiGraphicsExtractor graphics, WidgetSelectionList.@NonNull Entry entry, int outlineColor) {
   }

   @Environment(EnvType.CLIENT)
   public static class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<WidgetSelectionList.Entry> {
      public final AbstractWidget widget;

      public Entry(AbstractWidget widget) {
         this.widget = widget;
      }

      @NotNull
      public Component getNarration() {
         return CommonComponents.EMPTY;
      }

      public void extractContent(@NonNull GuiGraphicsExtractor graphics, int mx, int my, boolean hovered, float pt) {
         this.widget.setY(this.getContentY());
         this.widget.extractRenderState(graphics, mx, my, pt);
      }

      public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean bl) {
         return this.widget.mouseClicked(event, bl);
      }

      public boolean mouseScrolled(double mx, double my, double delta, double d1) {
         return this.widget.mouseScrolled(mx, my, delta, d1);
      }

      public boolean mouseDragged(@NotNull MouseButtonEvent event, double dragX, double dragY) {
         return this.widget.mouseDragged(event, dragX, dragY);
      }

      public boolean mouseReleased(@NotNull MouseButtonEvent event) {
         return this.widget.mouseReleased(event);
      }

      public boolean keyPressed(@NotNull KeyEvent event) {
         return this.widget.keyPressed(event);
      }

      public boolean charTyped(@NotNull CharacterEvent event) {
         return this.widget.charTyped(event);
      }

      public boolean keyReleased(@NotNull KeyEvent event) {
         return this.widget.keyReleased(event);
      }

      public boolean isMouseOver(double mx, double my) {
         return this.widget.isMouseOver(mx, my);
      }
   }
}
