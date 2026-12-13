package eu.midnightdust.lib.config;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ButtonEntry extends Entry<ButtonEntry> {
   private static final Font textRenderer = Minecraft.getInstance().font;
   public final Component text;
   public final List<AbstractWidget> buttons;
   public final EntryInfo info;
   public boolean centered = false;
   public MultiLineTextWidget title;

   public ButtonEntry(List<AbstractWidget> buttons, Component text, EntryInfo info) {
      this.buttons = buttons;
      this.text = text;
      this.info = info;
      if (info != null && info.comment != null) {
         this.centered = info.comment.centered();
      }

      int scaledWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
      if (text != null && (!text.getString().contains("spacer") || !buttons.isEmpty())) {
         this.title = new MultiLineTextWidget(12, 0, text.copy(), textRenderer).setCentered(this.centered);
         if (info != null) {
            this.title.setTooltip(info.getTooltip(false));
         }

         this.title.setMaxWidth(!buttons.isEmpty() ? buttons.get(buttons.size() > 2 ? buttons.size() - 1 : 0).getX() - 16 : scaledWidth - 24);
         if (this.centered) {
            this.title.setX(scaledWidth / 2 - this.title.getWidth() / 2);
         }
      }
   }

   public void extractContent(GuiGraphicsExtractor context, int mouseX, int mouseY, boolean hovered, float tickDelta) {
      int y = this.getY();
      this.buttons.forEach(b -> {
         b.setY(y);
         b.extractRenderState(context, mouseX, mouseY, tickDelta);
      });
      if (this.title != null) {
         this.title.setY(y + 5);
         this.title.extractRenderState(context, mouseX, mouseY, tickDelta);
      }

      if (this.info != null && this.info.entry != null && !this.buttons.isEmpty() && this.info.entry.idMode() != -1) {
         Identifier id = Identifier.tryParse(this.info.tempValue);
         Item item = this.info.entry.idMode() == 0 ? (Item)BuiltInRegistries.ITEM.getValue(id) : ((Block)BuiltInRegistries.BLOCK.getValue(id)).asItem();
         ItemStack stack = new ItemStack(
            Holder.direct(item, DataComponentMap.builder().set(DataComponents.ITEM_MODEL, Identifier.tryParse(this.info.tempValue)).build())
         );
         context.fakeItem(stack, this.buttons.get(0).getX() + this.buttons.get(0).getWidth() - 18, y + 2);
      }
   }

   public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
      if (this.info != null && this.info.comment != null && !this.info.comment.url().isBlank()) {
         ConfirmLinkScreen.confirmLinkNow(Minecraft.getInstance().gui.screen(), this.info.comment.url(), true);
      }

      return super.mouseClicked(click, doubled);
   }

   public List<? extends GuiEventListener> children() {
      return Lists.newArrayList(this.buttons);
   }

   public List<? extends NarratableEntry> narratables() {
      return Lists.newArrayList(this.buttons);
   }
}
