package com.seibel.distanthorizons.common.wrappers.gui.updater;

import com.seibel.distanthorizons.common.wrappers.gui.DhScreen;
import com.seibel.distanthorizons.common.wrappers.gui.DhScreenUtil;
import com.seibel.distanthorizons.common.wrappers.gui.GuiHelper;
import com.seibel.distanthorizons.core.dependencyInjection.SingletonInjector;
import com.seibel.distanthorizons.core.jar.installer.MarkdownFormatter;
import com.seibel.distanthorizons.core.jar.installer.ModrinthGetter;
import com.seibel.distanthorizons.core.logging.DhLogger;
import com.seibel.distanthorizons.core.logging.DhLoggerBuilder;
import com.seibel.distanthorizons.core.wrapperInterfaces.IVersionConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ChangelogScreen extends DhScreen {
   private static final DhLogger LOGGER = new DhLoggerBuilder().build();
   private Screen parent;
   private String versionID;
   private List<String> changelog;
   private ChangelogScreen.TextArea changelogArea;
   public boolean usable = false;

   public ChangelogScreen(Screen parent) {
      this(parent, null);
      if (!ModrinthGetter.initted) {
         ModrinthGetter.init();
      }

      if (ModrinthGetter.initted) {
         if (ModrinthGetter.mcVersions.contains(SingletonInjector.INSTANCE.get(IVersionConstants.class).getMinecraftVersion())) {
            String versionID = ModrinthGetter.getLatestIDForVersion(SingletonInjector.INSTANCE.get(IVersionConstants.class).getMinecraftVersion());
            if (versionID != null) {
               try {
                  this.setupChangelog(versionID);
                  this.usable = true;
               } catch (Exception e) {
                  LOGGER.error("failed to setup changelog, error: [" + e.getMessage() + "].", e);
               }
            }
         }
      }
   }

   public ChangelogScreen(Screen parent, String versionID) {
      super(GuiHelper.Translatable("distanthorizons.updater.title"));
      this.parent = parent;
      this.versionID = versionID;
      if (versionID != null) {
         try {
            this.setupChangelog(versionID);
            this.usable = true;
         } catch (Exception e) {
            e.printStackTrace();
         }
      }
   }

   private void setupChangelog(String versionID) {
      this.changelog = new ArrayList<>();
      this.changelog.add("§lChangelog for " + ModrinthGetter.releaseNames.get(versionID) + "§r");
      this.changelog.add("");
      this.changelog.add("");
      String changelog = ModrinthGetter.changeLogs.get(versionID);
      if (changelog == null) {
         changelog = "";
      }

      String[] unwrappedChangelog = new MarkdownFormatter.MinecraftFormat().convertTo(changelog).split("\\n");

      for (String str : unwrappedChangelog) {
         this.changelog.addAll(MarkdownFormatter.splitString(str, 75));
      }
   }

   protected void init() {
      super.init();
      if (this.usable) {
         this.addBtn(GuiHelper.MakeBtn(GuiHelper.Translatable("distanthorizons.general.back"), 5, this.height - 25, 100, 20, btn -> this.onClose()));
         this.changelogArea = new ChangelogScreen.TextArea(this.minecraft, this.width * 2, this.height, 32, 32, 10);

         for (int i = 0; i < this.changelog.size(); i++) {
            this.changelogArea.addButton(GuiHelper.TextOrLiteral(this.changelog.get(i)));
         }
      }
   }

   public void extractRenderState(GuiGraphicsExtractor matrices, int mouseX, int mouseY, float delta) {
      if (this.usable) {
         int maxScroll = this.changelogArea.maxScrollAmount();
         double scrollAmount = (double)mouseY / this.height * 1.1 * maxScroll;
         this.changelogArea.setScrollAmount(scrollAmount);
         super.extractRenderState(matrices, mouseX, mouseY, delta);
         this.changelogArea.extractRenderState(matrices, mouseX, mouseY, delta);
         this.DhDrawCenteredString(matrices, this.font, this.title, this.width / 2, 15, 16777215);
      }
   }

   public void onClose() {
      DhScreenUtil.setScreen(this.parent);
   }

   public static class ButtonEntry extends Entry<ChangelogScreen.ButtonEntry> {
      private static final Font textRenderer = Minecraft.getInstance().font;
      private final Component text;
      private final List<AbstractWidget> children = new ArrayList<>();

      private ButtonEntry(Component text) {
         this.text = text;
      }

      public static ChangelogScreen.ButtonEntry create(Component text) {
         return new ChangelogScreen.ButtonEntry(text);
      }

      public void extractContent(GuiGraphicsExtractor matrices, int y, int x, boolean hovered, float tickDelta) {
         matrices.text(textRenderer, this.text, 12, y + 5, 16777215);
      }

      public List<? extends GuiEventListener> children() {
         return this.children;
      }

      public List<? extends NarratableEntry> narratables() {
         return this.children;
      }
   }

   public static class TextArea extends ContainerObjectSelectionList<ChangelogScreen.ButtonEntry> {
      Font textRenderer;

      public TextArea(Minecraft minecraftClient, int canvasWidth, int canvasHeight, int topMargin, int botMargin, int itemSpacing) {
         super(minecraftClient, canvasWidth, canvasHeight - (topMargin + botMargin), topMargin, itemSpacing);
         this.centerListVertically = false;
         this.textRenderer = minecraftClient.font;
      }

      public void addButton(Component text) {
         this.addEntry(ChangelogScreen.ButtonEntry.create(text));
      }

      public int getRowWidth() {
         return 10000;
      }
   }
}
