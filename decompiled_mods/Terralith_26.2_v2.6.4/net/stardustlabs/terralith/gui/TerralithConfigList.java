package net.stardustlabs.terralith.gui;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.CycleButton.Builder;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.stardustlabs.terralith.client.ConfigListBuilder;

public class TerralithConfigList extends ContainerObjectSelectionList<TerralithConfigList.Entry> implements ConfigListBuilder {
   public TerralithConfigList(Minecraft minecraft, int width, TerralithConfigScreen parent) {
      super(minecraft, width, parent.layout.getContentHeight(), parent.layout.getHeaderHeight(), 25);
   }

   @Override
   public void addCategory(String name, Font font) {
      this.addEntry(new StringWidget(TerralithConfigScreen.text("category." + name).copy().withStyle(ChatFormatting.YELLOW), font));
   }

   @Override
   public void addText(String name, Font font) {
      Component text = Component.literal("⚠ ")
         .withStyle(ChatFormatting.DARK_RED)
         .append(TerralithConfigScreen.text("text." + name).copy().withStyle(ChatFormatting.RED).append(Component.literal("\n ")));
      MultiLineTextWidget widget = new MultiLineTextWidget(text, font);
      widget.setMaxWidth(this.getRowWidth());
      this.addEntry(widget);
   }

   @Override
   public void addBoolean(String name, Consumer<Boolean> setter, boolean value, boolean base) {
      Builder<Boolean> button = CycleButton.onOffBuilder(value);
      MutableComponent text = Component.empty();
      text.append(TerralithConfigScreen.option(name + ".tooltip"));
      text.append(CommonComponents.NEW_LINE);
      text.append(Component.translatable("config.terralith.default"));
      text.append(base ? "§eON" : "§eOFF");
      button.withTooltip(__ -> Tooltip.create(text));
      this.addEntry(button.create(TerralithConfigScreen.option(name), (__, bool) -> setter.accept(bool)));
   }

   public void addEntry(AbstractWidget widget) {
      widget.setX(this.width / 2 - 155);
      widget.setY(0);
      widget.setHeight(20);
      widget.setWidth(310);
      this.addEntry(new TerralithConfigList.Entry(widget));
   }

   public int getRowWidth() {
      return 310;
   }

   public void updateSize(int width, HeaderAndFooterLayout layout) {
      super.updateSize(width, layout);
      this.children().forEach(entry -> entry.widget.setX(width / 2 - 155));
   }

   static class Entry extends net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<TerralithConfigList.Entry> {
      final AbstractWidget widget;

      Entry(AbstractWidget widget) {
         this.widget = widget;
      }

      public List<? extends GuiEventListener> children() {
         return List.of(this.widget);
      }

      public List<? extends NarratableEntry> narratables() {
         return List.of(this.widget);
      }

      public void extractContent(GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, boolean hovering, float partialTick) {
         this.widget.setY(this.getY());
         this.widget.extractRenderState(guiGraphicsExtractor, mouseX, mouseY, partialTick);
      }
   }
}
