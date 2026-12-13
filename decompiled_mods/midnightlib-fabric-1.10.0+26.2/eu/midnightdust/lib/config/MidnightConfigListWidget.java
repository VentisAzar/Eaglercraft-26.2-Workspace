package eu.midnightdust.lib.config;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

public class MidnightConfigListWidget extends ContainerObjectSelectionList<ButtonEntry> {
   public boolean renderHeaderSeparator = true;

   public MidnightConfigListWidget(Minecraft client, int width, int height, int y, int itemHeight) {
      super(client, width, height, y, itemHeight);
   }

   public int scrollBarX() {
      return this.width - 7;
   }

   public void extractListSeparators(GuiGraphicsExtractor context) {
      if (this.renderHeaderSeparator) {
         super.extractListSeparators(context);
      } else {
         context.blit(
            RenderPipelines.GUI_TEXTURED,
            this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR,
            this.getX(),
            this.getBottom(),
            0.0F,
            0.0F,
            this.getWidth(),
            2,
            32,
            2
         );
      }
   }

   public void addButton(List<AbstractWidget> buttons, Component text, EntryInfo info) {
      this.addEntry(new ButtonEntry(buttons, text, info));
   }

   public void clear() {
      this.clearEntries();
   }

   public int getRowWidth() {
      return 10000;
   }
}
