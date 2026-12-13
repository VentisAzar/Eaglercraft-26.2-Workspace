package com.terraformersmc.modmenu.gui.widget;

import com.terraformersmc.modmenu.api.UpdateInfo;
import com.terraformersmc.modmenu.config.ModMenuConfig;
import com.terraformersmc.modmenu.gui.ModsScreen;
import com.terraformersmc.modmenu.util.mod.Mod;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.Map.Entry;
import net.fabricmc.loader.api.metadata.ContactInformation;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.CreditsAndAttributionScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Util;

public class DescriptionListWidget extends AbstractSelectionList<DescriptionListWidget.DescriptionEntry> {
   private static final Component HAS_UPDATE_TEXT = Component.translatable("modmenu.hasUpdate");
   private static final Component EXPERIMENTAL_TEXT = Component.translatable("modmenu.experimental").withStyle(ChatFormatting.GOLD);
   private static final Component DOWNLOAD_TEXT = Component.translatable("modmenu.downloadLink")
      .withStyle(ChatFormatting.BLUE)
      .withStyle(ChatFormatting.UNDERLINE);
   private static final Component CHILD_HAS_UPDATE_TEXT = Component.translatable("modmenu.childHasUpdate");
   private static final Component LINKS_TEXT = Component.translatable("modmenu.links");
   private static final Component SOURCE_TEXT = Component.translatable("modmenu.source").withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.UNDERLINE);
   private static final Component LICENSE_TEXT = Component.translatable("modmenu.license");
   private static final Component VIEW_CREDITS_TEXT = Component.translatable("modmenu.viewCredits")
      .withStyle(ChatFormatting.BLUE)
      .withStyle(ChatFormatting.UNDERLINE);
   private static final Component CREDITS_TEXT = Component.translatable("modmenu.credits");
   private final ModsScreen parent;
   private final Font textRenderer;
   private Mod selectedMod = null;

   public DescriptionListWidget(Minecraft client, int width, int height, int y, int itemHeight, DescriptionListWidget copyFrom, ModsScreen parent) {
      super(client, width, height, y, itemHeight);
      this.parent = parent;
      this.textRenderer = client.font;
      if (copyFrom != null) {
         this.updateSelectedMod(copyFrom.selectedMod);
         this.setScrollAmount(copyFrom.scrollAmount());
      }

      if (parent.getSelectedEntry() != null) {
         this.updateSelectedMod(parent.getSelectedEntry().getMod());
      }
   }

   public DescriptionListWidget.DescriptionEntry getSelected() {
      return null;
   }

   public int getRowWidth() {
      return this.width - 10;
   }

   protected int scrollBarX() {
      return this.width - 6 + this.getX();
   }

   public void updateWidgetNarration(NarrationElementOutput builder) {
      if (this.selectedMod != null) {
         builder.add(NarratedElementType.TITLE, this.selectedMod.getTranslatedName() + " " + this.selectedMod.getPrefixedVersion());
      }
   }

   private void rebuildUI() {
      if (this.selectedMod != null) {
         DescriptionListWidget.DescriptionEntry emptyEntry = new DescriptionListWidget.DescriptionEntry(FormattedCharSequence.EMPTY);
         int wrapWidth = this.getRowWidth() - 5;
         Mod mod = this.selectedMod;
         Component description = mod.getFormattedDescription();
         if (!description.getString().isEmpty()) {
            for (FormattedCharSequence line : this.textRenderer.split(description, wrapWidth)) {
               this.addEntry(new DescriptionListWidget.DescriptionEntry(line));
            }
         }

         if (ModMenuConfig.UPDATE_CHECKER.getValue() && !ModMenuConfig.DISABLE_UPDATE_CHECKER.getValue().contains(mod.getId())) {
            UpdateInfo updateInfo = mod.getUpdateInfo();
            if (updateInfo != null && updateInfo.isUpdateAvailable()) {
               this.addEntry(emptyEntry);
               int index = 0;

               for (FormattedCharSequence line : this.textRenderer.split(HAS_UPDATE_TEXT, wrapWidth - 11)) {
                  DescriptionListWidget.DescriptionEntry entry = new DescriptionListWidget.DescriptionEntry(line);
                  if (index == 0) {
                     entry.setUpdateTextEntry();
                  }

                  this.addEntry(entry);
                  index++;
               }

               for (FormattedCharSequence line : this.textRenderer.split(EXPERIMENTAL_TEXT, wrapWidth - 16)) {
                  this.addEntry(new DescriptionListWidget.DescriptionEntry(line, 8));
               }

               Component updateMessage = updateInfo.getUpdateMessage();
               String downloadLink = updateInfo.getDownloadLink();
               if (updateMessage == null) {
                  updateMessage = DOWNLOAD_TEXT;
               } else if (downloadLink != null) {
                  updateMessage = updateMessage.copy().withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.UNDERLINE);
               }

               for (FormattedCharSequence line : this.textRenderer.split(updateMessage, wrapWidth - 16)) {
                  if (downloadLink != null) {
                     this.addEntry(new DescriptionListWidget.LinkEntry(line, downloadLink, 8));
                  } else {
                     this.addEntry(new DescriptionListWidget.DescriptionEntry(line, 8));
                  }
               }
            }

            if (mod.getChildHasUpdate()) {
               this.addEntry(emptyEntry);
               int index = 0;

               for (FormattedCharSequence line : this.textRenderer.split(CHILD_HAS_UPDATE_TEXT, wrapWidth - 11)) {
                  DescriptionListWidget.DescriptionEntry entry = new DescriptionListWidget.DescriptionEntry(line);
                  if (index == 0) {
                     entry.setUpdateTextEntry();
                  }

                  this.addEntry(entry);
                  index++;
               }
            }
         }

         Map<String, String> links = mod.getLinks();
         String sourceLink = mod.getSource();
         if ((!links.isEmpty() || sourceLink != null) && !ModMenuConfig.HIDE_MOD_LINKS.getValue()) {
            this.addEntry(emptyEntry);

            for (FormattedCharSequence line : this.textRenderer.split(LINKS_TEXT, wrapWidth)) {
               this.addEntry(new DescriptionListWidget.DescriptionEntry(line));
            }

            if (sourceLink != null) {
               int indent = 8;

               for (FormattedCharSequence line : this.textRenderer.split(SOURCE_TEXT, wrapWidth - 16)) {
                  this.addEntry(new DescriptionListWidget.LinkEntry(line, sourceLink, indent));
                  indent = 16;
               }
            }

            links.forEach(
               (key, value) -> {
                  int indentx = 8;

                  for (FormattedCharSequence linex : this.textRenderer
                     .split(Component.translatable(key).withStyle(ChatFormatting.BLUE).withStyle(ChatFormatting.UNDERLINE), wrapWidth - 16)) {
                     this.addEntry(new DescriptionListWidget.LinkEntry(linex, value, indentx));
                     indentx = 16;
                  }
               }
            );
         }

         Set<String> licenses = mod.getLicense();
         if (!ModMenuConfig.HIDE_MOD_LICENSE.getValue() && !licenses.isEmpty()) {
            this.addEntry(emptyEntry);

            for (FormattedCharSequence line : this.textRenderer.split(LICENSE_TEXT, wrapWidth)) {
               this.addEntry(new DescriptionListWidget.DescriptionEntry(line));
            }

            for (String license : licenses) {
               int indent = 8;

               for (FormattedCharSequence line : this.textRenderer.split(Component.literal(license), wrapWidth - 16)) {
                  this.addEntry(new DescriptionListWidget.DescriptionEntry(line, indent));
                  indent = 16;
               }
            }
         }

         if (!ModMenuConfig.HIDE_MOD_CREDITS.getValue()) {
            if ("minecraft".equals(mod.getId())) {
               this.addEntry(emptyEntry);

               for (FormattedCharSequence line : this.textRenderer.split(VIEW_CREDITS_TEXT, wrapWidth)) {
                  this.addEntry(new DescriptionListWidget.MojangCreditsEntry(line));
               }
            } else if (!"java".equals(mod.getId())) {
               SortedMap<String, Set<String>> credits = mod.getCredits();
               if (!credits.isEmpty()) {
                  this.addEntry(emptyEntry);

                  for (FormattedCharSequence line : this.textRenderer.split(CREDITS_TEXT, wrapWidth)) {
                     this.addEntry(new DescriptionListWidget.DescriptionEntry(line));
                  }

                  Iterator<Entry<String, Set<String>>> iterator = credits.entrySet().iterator();

                  while (iterator.hasNext()) {
                     int indent = 8;
                     Entry<String, Set<String>> role = iterator.next();

                     for (FormattedCharSequence line : this.textRenderer.split(this.creditsRoleText(role.getKey()), wrapWidth - 16)) {
                        this.addEntry(new DescriptionListWidget.DescriptionEntry(line, indent));
                        indent = 16;
                     }

                     for (String contributor : role.getValue()) {
                        int var48 = 16;

                        for (FormattedCharSequence line : this.textRenderer.split(Component.literal(contributor), wrapWidth - 24)) {
                           ContactInformation contact = mod.getContact(contributor);
                           if (contact != null && contact.get("email").isPresent()) {
                              this.addEntry(new DescriptionListWidget.MailableContactEntry(line, (String)contact.get("email").get(), var48));
                           } else {
                              this.addEntry(new DescriptionListWidget.DescriptionEntry(line, var48));
                           }

                           var48 = 24;
                        }
                     }

                     if (iterator.hasNext()) {
                        this.addEntry(emptyEntry);
                     }
                  }
               }
            }
         }
      }
   }

   public void updateSelectedMod(Mod mod) {
      this.selectedMod = mod;
      this.clearEntries();
      this.setScrollAmount(-Double.MAX_VALUE);
      this.rebuildUI();
   }

   public void extractListItems(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
      this.enableScissor(drawContext);
      super.extractListItems(drawContext, mouseX, mouseY, delta);
      drawContext.disableScissor();
   }

   private Component creditsRoleText(String roleName) {
      String translationKey = roleName.replaceAll("[ -]", "_").toLowerCase();
      String fallback = roleName.endsWith("r") ? roleName + "s" : roleName;
      return Component.translatableWithFallback("modmenu.credits.role." + translationKey, fallback).append(Component.literal(":"));
   }

   protected class DescriptionEntry extends net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry<DescriptionListWidget.DescriptionEntry> {
      protected FormattedCharSequence text;
      protected int indent;
      public boolean updateTextEntry = false;

      public DescriptionEntry(FormattedCharSequence text, int indent) {
         this.text = text;
         this.indent = indent;
      }

      public DescriptionEntry(FormattedCharSequence text) {
         this(text, 0);
      }

      public DescriptionListWidget.DescriptionEntry setUpdateTextEntry() {
         this.updateTextEntry = true;
         return this;
      }

      public void extractContent(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, boolean isSelected, float delta) {
         int x = this.getX();
         int y = this.getContentY();
         if (this.updateTextEntry) {
            UpdateAvailableBadge.renderBadge(drawContext, x + this.indent, y);
            x += 11;
         }

         drawContext.text(DescriptionListWidget.this.textRenderer, this.text, x + this.indent, y, -5592406);
      }

      public boolean isMouseOver(double mouseX, double mouseY) {
         if (!super.isMouseOver(mouseX, mouseY)) {
            return false;
         }

         int width = DescriptionListWidget.this.textRenderer.width(this.text);
         if (this.updateTextEntry) {
            width += 11;
         }

         double relativeX = mouseX - DescriptionListWidget.this.getRowLeft() - this.indent;
         return relativeX >= 0.0 && relativeX < width;
      }

      public List<? extends GuiEventListener> children() {
         return Collections.emptyList();
      }

      public List<? extends NarratableEntry> narratables() {
         return Collections.emptyList();
      }
   }

   protected class LinkEntry extends DescriptionListWidget.DescriptionEntry {
      private final String link;

      public LinkEntry(FormattedCharSequence text, String link, int indent) {
         super(text, indent);
         this.link = link;
      }

      public LinkEntry(FormattedCharSequence text, String link) {
         this(text, link, 0);
      }

      public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
         if (this.isMouseOver(click.x(), click.y())) {
            DescriptionListWidget.this.minecraft.gui.setScreen(new ConfirmLinkScreen(open -> {
               if (open) {
                  Util.getPlatform().openUri(this.link);
               }

               DescriptionListWidget.this.minecraft.gui.setScreen(DescriptionListWidget.this.parent);
            }, this.link, false));
         }

         return super.mouseClicked(click, doubleClick);
      }
   }

   protected class MailableContactEntry extends DescriptionListWidget.DescriptionEntry {
      private final String email;

      public MailableContactEntry(FormattedCharSequence text, String email, int indent) {
         super(text, indent);
         this.email = email;
      }

      public MailableContactEntry(FormattedCharSequence text, String link) {
         this(text, link, 0);
      }

      @Override
      public void extractContent(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, boolean isSelected, float delta) {
         super.extractContent(drawContext, mouseX, mouseY, isSelected, delta);
         drawContext.text(
            DescriptionListWidget.this.textRenderer,
            Component.literal(" ").append(Component.literal("✉")),
            this.getContentX() + this.indent + DescriptionListWidget.this.textRenderer.width(this.text) + 1,
            this.getContentY(),
            -5592406
         );
      }

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (this.isMouseOver(event.x(), event.y())) {
            DescriptionListWidget.this.minecraft.gui.setScreen(new ConfirmLinkScreen(open -> {
               if (open) {
                  Util.getPlatform().openUri("mailto:" + this.email);
               }

               DescriptionListWidget.this.minecraft.gui.setScreen(DescriptionListWidget.this.parent);
            }, "mailto:" + this.email, false));
         }

         return super.mouseClicked(event, doubleClick);
      }
   }

   protected class MojangCreditsEntry extends DescriptionListWidget.DescriptionEntry {
      public MojangCreditsEntry(FormattedCharSequence text) {
         super(text);
      }

      public boolean mouseClicked(MouseButtonEvent click, boolean doubleClick) {
         if (this.isMouseOver(click.x(), click.y())) {
            DescriptionListWidget.this.minecraft.gui.setScreen(new DescriptionListWidget.MojangCreditsEntry.MinecraftCredits());
         }

         return super.mouseClicked(click, doubleClick);
      }

      class MinecraftCredits extends CreditsAndAttributionScreen {
         public MinecraftCredits() {
            super(DescriptionListWidget.this.parent);
         }
      }
   }
}
