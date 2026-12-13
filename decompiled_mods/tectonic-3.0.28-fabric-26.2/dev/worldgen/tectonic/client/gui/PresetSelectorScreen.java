package dev.worldgen.tectonic.client.gui;

import dev.worldgen.apollib.Apollib;
import dev.worldgen.apollib.client.gui.ApollibConfigScreen;
import dev.worldgen.tectonic.Tectonic;
import dev.worldgen.tectonic.config.ConfigPresets;
import dev.worldgen.tectonic.config.ConfigState;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class PresetSelectorScreen extends Screen {
   private final ApollibConfigScreen<ConfigState> parent;
   private PresetSelectorScreen.PresetList list;
   final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

   public PresetSelectorScreen(ApollibConfigScreen<?> parent) {
      super(text("title"));
      this.parent = (ApollibConfigScreen<ConfigState>)parent;
   }

   public void init() {
      this.layout.addTitleHeader(this.title, this.font);
      this.list = (PresetSelectorScreen.PresetList)this.layout.addToContents(new PresetSelectorScreen.PresetList(this.minecraft, this.width, this));
      ConfigPresets.acceptPresets(this.list::addEntry);
      LinearLayout footer = (LinearLayout)this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
      footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).build());
      this.layout.visitWidgets(x$0 -> this.addRenderableWidget(x$0));
      this.repositionElements();
   }

   protected void repositionElements() {
      this.layout.arrangeElements();
      if (this.list != null) {
         this.list.updateSize(this.width, this.layout);
      }
   }

   public void onClose() {
      this.parent.onClose();
   }

   public static Component text(String name) {
      if (Objects.equals(name, "overkill")) {
         if (Apollib.isModLoaded("distant_horizons")) {
            name = "overkill.dh";
         } else if (Apollib.isModLoaded("voxy")) {
            name = "overkill.voxy";
         }
      }

      return Component.translatable("preset.tectonic." + name);
   }

   public class PresetList extends ContainerObjectSelectionList<PresetSelectorScreen.PresetList.Entry> {
      public PresetList(Minecraft minecraft, int width, PresetSelectorScreen parent) {
         super(minecraft, width, parent.layout.getContentHeight(), parent.layout.getHeaderHeight(), 25);
      }

      public void addEntry(String name, ConfigState state, int color) {
         this.addEntry(new PresetSelectorScreen.PresetList.Entry(name, state, color));
      }

      public int getRowWidth() {
         return 310;
      }

      public void updateSize(int width, HeaderAndFooterLayout layout) {
         super.updateSize(width, layout);
         this.children().forEach(entry -> entry.widget.setX(width / 2 - 155));
      }

      public class Entry extends net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<PresetSelectorScreen.PresetList.Entry> {
         final Button widget;
         final ConfigState state;

         Entry(String name, ConfigState state, int color) {
            this.widget = Button.builder(PresetSelectorScreen.text(name).copy().withColor(color), this::select).width(310).build();
            this.state = state;
         }

         private void select(Button button) {
            Tectonic.CONFIG.setState(this.state.copy());
            Tectonic.CONFIG.save();
            PresetSelectorScreen.this.onClose();
         }

         public void extractContent(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, boolean hovering, float partialTick) {
            this.widget.setY(this.getY());
            this.widget.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
         }

         public List<? extends GuiEventListener> children() {
            return List.of(this.widget);
         }

         public List<? extends NarratableEntry> narratables() {
            return List.of(this.widget);
         }
      }
   }
}
