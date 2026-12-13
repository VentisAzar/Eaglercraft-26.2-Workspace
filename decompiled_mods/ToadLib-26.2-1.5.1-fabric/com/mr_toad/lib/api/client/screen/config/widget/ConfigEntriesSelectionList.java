package com.mr_toad.lib.api.client.screen.config.widget;

import com.mr_toad.lib.api.client.screen.ex.widget.ExObjectSelectionList;
import com.mr_toad.lib.api.config.entry.ConfigEntry;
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
public class ConfigEntriesSelectionList extends ExObjectSelectionList<ConfigEntriesSelectionList.Entry> {
   public ConfigEntriesSelectionList(Minecraft minecraft, int w, int h, int y, int ih) {
      super(minecraft, w, h, y, ih);
   }

   @Override
   public Optional<ConfigEntriesSelectionList.Entry> getEntryAt(double mx, double my) {
      return this.children().stream().filter(entry -> entry.isMouseOver(mx, my)).findFirst();
   }

   protected void extractSelection(@NonNull GuiGraphicsExtractor graphics, ConfigEntriesSelectionList.@NonNull Entry entry, int outlineColor) {
   }

   @Environment(EnvType.CLIENT)
   public static class Entry extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<ConfigEntriesSelectionList.Entry> {
      public final AbstractWidget widget;
      public final ConfigEntry<?, ?> entry;

      public Entry(AbstractWidget widget, ConfigEntry<?, ?> entry) {
         this.widget = widget;
         this.entry = entry;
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
