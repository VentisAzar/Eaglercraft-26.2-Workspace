package net.caffeinemc.mods.sodium.client.gui.widgets;

import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.util.List;
import java.util.function.Consumer;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.ExternalPage;
import net.caffeinemc.mods.sodium.client.config.structure.ModOptions;
import net.caffeinemc.mods.sodium.client.config.structure.Option;
import net.caffeinemc.mods.sodium.client.config.structure.OptionGroup;
import net.caffeinemc.mods.sodium.client.config.structure.OptionPage;
import net.caffeinemc.mods.sodium.client.config.structure.Page;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.gui.Layout;
import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.caffeinemc.mods.sodium.client.gui.options.control.AbstractOptionList;
import net.caffeinemc.mods.sodium.client.gui.options.control.Control;
import net.caffeinemc.mods.sodium.client.gui.options.control.ControlElement;
import net.caffeinemc.mods.sodium.client.gui.options.control.ExternalButtonControl;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class OptionListWidget extends AbstractOptionList {
   private List<Option.OptionNameSource> filteredOptions = null;
   private final Reference2ReferenceMap<Page, OptionListWidget.SectionInfo> pageToSectionInfo = new Reference2ReferenceOpenHashMap();
   private final Consumer<Page> onPageFocused;
   private OptionListWidget.SectionInfo lastFocusedSection;
   private boolean ignoreNextScrollUpdate = false;
   private int entryHeight;

   public OptionListWidget(Screen screen, Dim2i dim, Consumer<Page> onPageFocused) {
      super(dim.insetLeft(3));
      this.onPageFocused = onPageFocused;
      this.rebuild(screen);
   }

   public void setFilteredOptions(List<Option.OptionNameSource> filteredOptions) {
      this.filteredOptions = filteredOptions;
   }

   public void clearFilter() {
      this.filteredOptions = null;
   }

   public void rebuild(Screen screen) {
      int x = this.getX();
      int y = this.getY();
      int width = this.getWidth() - 5 - 7;
      int height = this.getHeight();
      this.clearChildren();
      this.controls.clear();
      this.pageToSectionInfo.clear();
      this.scrollbar = this.addRenderableChild(new ScrollbarWidget(new Dim2i(x + width + 5, y, 7, height), this::updateSectionFocus));
      this.entryHeight = Layout.entryHeight(this.font);
      int listHeight;
      if (this.filteredOptions != null) {
         listHeight = this.renderFilteredOptions(screen, x, y, width);
      } else {
         listHeight = this.renderAllPages(screen, x, y, width);
      }

      this.updateSectionFocus(this.scrollbar.getScrollAmount());
      this.scrollbar.setScrollbarContext(listHeight);
   }

   private int renderFilteredOptions(Screen screen, int x, int y, int width) {
      int listHeight = -12;
      Option.OptionNameSource lastSource = null;

      for (Option.OptionNameSource source : this.filteredOptions) {
         Option option = source.getOption();
         Control control = option.getControl();
         ModOptions modOptions = source.getModOptions();
         OptionPage page = source.getPage();
         ColorTheme theme = modOptions.theme();
         if (lastSource == null || lastSource.getModOptions() != modOptions) {
            listHeight += 12;
            OptionListWidget.ModHeaderWidget modHeader = new OptionListWidget.ModHeaderWidget(
               this, new Dim2i(x, y + listHeight, width, this.entryHeight), modOptions, theme
            );
            this.addRenderableChild(modHeader);
            listHeight += this.entryHeight;
         }

         if (lastSource == null || lastSource.getPage() != page) {
            listHeight += 6;
            OptionListWidget.PageHeaderWidget pageHeader = new OptionListWidget.PageHeaderWidget(
               this, new Dim2i(x, y + listHeight, width, this.entryHeight), page, theme
            );
            this.addRenderableChild(pageHeader);
            listHeight += this.entryHeight;
         }

         if (lastSource == null || lastSource.getOptionGroup() != source.getOptionGroup()) {
            listHeight += 3;
         }

         ControlElement element = control.createElement(screen, this, new Dim2i(x, y + listHeight, width, this.entryHeight).insetLeft(3), theme);
         this.addRenderableChild(element);
         this.controls.add(element);
         listHeight += this.entryHeight;
         lastSource = source;
      }

      return listHeight;
   }

   private int renderAllPages(Screen screen, int x, int y, int width) {
      int listHeight = -12;

      for (ModOptions modOptions : ConfigManager.CONFIG.getModOptions()) {
         if (!modOptions.pages().isEmpty()) {
            ColorTheme theme = modOptions.theme();
            listHeight += 12;
            int modHeaderStart = listHeight;
            OptionListWidget.ModHeaderWidget modHeader = new OptionListWidget.ModHeaderWidget(
               this, new Dim2i(x, y + listHeight, width, this.entryHeight), modOptions, theme
            );
            this.addRenderableChild(modHeader);
            listHeight += this.entryHeight;
            UnmodifiableIterator var11 = modOptions.pages().iterator();

            while (var11.hasNext()) {
               Page page = (Page)var11.next();
               int pageStartY = listHeight;
               if (!(page instanceof OptionPage)) {
                  if (!(page instanceof ExternalPage externalPage)) {
                     throw new IllegalStateException("Unknown page type: " + page.getClass());
                  }

                  listHeight += 6;
                  OptionListWidget.ExternalPageWidget externalPageWidget = new OptionListWidget.ExternalPageWidget(
                     screen, this, new Dim2i(x, y + listHeight, width, this.entryHeight), externalPage, theme
                  );
                  this.addRenderableChild(externalPageWidget);
                  listHeight += this.entryHeight;
               } else {
                  listHeight += 6;
                  OptionListWidget.PageHeaderWidget pageHeader = new OptionListWidget.PageHeaderWidget(
                     this, new Dim2i(x, y + listHeight, width, this.entryHeight), page, theme
                  );
                  this.addRenderableChild(pageHeader);
                  listHeight += this.entryHeight;
                  UnmodifiableIterator sectionInfo = page.groups().iterator();

                  while (sectionInfo.hasNext()) {
                     OptionGroup group = (OptionGroup)sectionInfo.next();
                     listHeight += 3;
                     if (group.name() != null) {
                        OptionListWidget.GroupHeaderWidget groupHeader = new OptionListWidget.GroupHeaderWidget(
                           this, new Dim2i(x, y + listHeight, width, this.entryHeight).insetLeft(3), group.name().getString()
                        );
                        this.addRenderableChild(groupHeader);
                        listHeight += this.entryHeight;
                     }

                     for (Option option : group.options()) {
                        Control control = option.getControl();
                        ControlElement element = control.createElement(screen, this, new Dim2i(x, y + listHeight, width, this.entryHeight).insetLeft(3), theme);
                        this.addRenderableChild(element);
                        this.controls.add(element);
                        listHeight += this.entryHeight;
                     }
                  }
               }

               int scrollJumpTarget = pageStartY;
               if (modHeaderStart != -1) {
                  scrollJumpTarget = modHeaderStart;
                  modHeaderStart = -1;
               }

               OptionListWidget.SectionInfo sectionInfo = new OptionListWidget.SectionInfo(modOptions, page, pageStartY, listHeight, scrollJumpTarget);
               this.pageToSectionInfo.put(page, sectionInfo);
            }
         }
      }

      return listHeight;
   }

   public void jumpToPage(Page page) {
      OptionListWidget.SectionInfo sectionInfo = (OptionListWidget.SectionInfo)this.pageToSectionInfo.get(page);
      if (sectionInfo != null) {
         this.ignoreNextScrollUpdate = true;
         this.scrollbar.scrollTo(sectionInfo.scrollJumpTarget);
      }
   }

   @Override
   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      graphics.enableScissor(this.getX(), this.getY(), this.getLimitX(), this.getLimitY());
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      graphics.disableScissor();
   }

   private void updateSectionFocus(int scrollAmount) {
      if (this.ignoreNextScrollUpdate) {
         this.ignoreNextScrollUpdate = false;
      } else {
         int highlightTarget = scrollAmount + this.getY() + Math.min(this.entryHeight * 3, this.getHeight() / 2);
         OptionListWidget.SectionInfo currentSection = null;
         ObjectIterator var4 = this.pageToSectionInfo.values().iterator();

         while (var4.hasNext()) {
            OptionListWidget.SectionInfo section = (OptionListWidget.SectionInfo)var4.next();
            if (highlightTarget >= section.startY && highlightTarget <= section.endY) {
               currentSection = section;
               break;
            }
         }

         if (currentSection != null && currentSection != this.lastFocusedSection) {
            this.lastFocusedSection = currentSection;
            this.onPageFocused.accept(currentSection.page());
         }
      }
   }

   private static void resetAllOptions(ModOptions modOptions) {
      UnmodifiableIterator var1 = modOptions.pages().iterator();

      while (var1.hasNext()) {
         Page page = (Page)var1.next();
         resetAllOptions(page);
      }
   }

   private static void resetAllOptions(Page page) {
      UnmodifiableIterator var1 = page.groups().iterator();

      while (var1.hasNext()) {
         OptionGroup group = (OptionGroup)var1.next();

         for (Option option : group.options()) {
            option.resetToDefault();
         }
      }
   }

   private static class ExternalPageWidget extends OptionListWidget.PageHeaderWidget {
      private final Screen screen;
      private final ExternalPage page;
      private final ColorTheme theme;

      public ExternalPageWidget(Screen screen, AbstractOptionList list, Dim2i dim, ExternalPage page, ColorTheme theme) {
         super(list, dim, "▶ ", page.name().getString(), theme, null);
         this.screen = screen;
         this.theme = theme;
         this.page = page;
      }

      @Override
      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         super.extractRenderState(graphics, mouseX, mouseY, delta);
         Component buttonText = ExternalButtonControl.formatExternalButtonText(true, this.theme);
         this.drawString(graphics, buttonText, this.getLimitX() - 6 - this.font.width(buttonText), this.getCenterY() + -4, -1);
         if (this.isHovered()) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
         }
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (event.button() == 0 && this.isMouseOver(event.x(), event.y())) {
            this.page.currentScreenConsumer().accept(this.screen);
            this.playClickSound();
            return true;
         } else {
            return false;
         }
      }
   }

   private static class GroupHeaderWidget extends OptionListWidget.HeaderWidget {
      public GroupHeaderWidget(AbstractOptionList list, Dim2i dim, String title) {
         super(list, dim, ChatFormatting.BOLD + title, -1, 1610612736, null);
      }
   }

   private abstract static class HeaderWidget extends AbstractWidget {
      final AbstractOptionList list;
      final String title;
      final int textColor;
      final int backgroundColor;
      final @Nullable ResetButton resetButton;

      public HeaderWidget(AbstractOptionList list, Dim2i dim, String title, int textColor, int backgroundColor, @Nullable Runnable resetAction) {
         super(dim);
         this.list = list;
         this.title = title;
         this.textColor = textColor;
         this.backgroundColor = backgroundColor;
         this.resetButton = resetAction == null ? null : new ResetButton(this, resetAction);
      }

      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         this.hovered = this.isMouseOver(mouseX, mouseY);
         this.drawRect(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY(), this.backgroundColor);
         this.drawString(graphics, this.truncateLabelToFit(this.title, 12), this.getX() + 6, this.getCenterY() + -4, this.textColor);
         if (this.resetButton != null) {
            this.resetButton.extractRenderState(graphics, mouseX, mouseY, delta);
         }
      }

      protected int rightReservedWidth() {
         return this.resetButton != null ? this.resetButton.getWidth() : 0;
      }

      protected String truncateLabelToFit(String name, int padding) {
         return this.truncateTextToFit(name, this.getWidth() - padding - this.rightReservedWidth());
      }

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         return this.resetButton != null && this.resetButton.mouseClicked(event, doubleClick);
      }

      @Override
      public int getY() {
         return super.getY() - this.list.getScrollAmount();
      }

      @Override
      public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent event) {
         return null;
      }
   }

   private static class ModHeaderWidget extends OptionListWidget.HeaderWidget {
      final Identifier icon;
      final boolean iconMonochrome;

      public ModHeaderWidget(AbstractOptionList list, Dim2i dim, ModOptions modOptions, ColorTheme theme) {
         super(list, dim, ChatFormatting.BOLD + modOptions.name(), theme.themeLighter, -1342177280, () -> OptionListWidget.resetAllOptions(modOptions));
         this.icon = modOptions.icon();
         this.iconMonochrome = modOptions.iconMonochrome();
      }

      @Override
      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         this.hovered = this.isMouseOver(mouseX, mouseY);
         this.drawRect(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY(), this.backgroundColor);
         int textOffset = 6;
         int textY = this.getCenterY() + -4;
         if (this.icon != null) {
            textOffset = VideoSettingsScreen.renderIconWithSpacing(
               graphics, this.icon, this.textColor, this.iconMonochrome, this.getX(), this.getY(), this.getHeight(), 4
            );
            textY = this.getCenterY() + -3;
         }

         this.drawString(graphics, this.truncateLabelToFit(this.title, textOffset), this.getX() + textOffset, textY, this.textColor);
         if (this.resetButton != null) {
            this.resetButton.extractRenderState(graphics, mouseX, mouseY, delta);
         }
      }
   }

   private static class PageHeaderWidget extends OptionListWidget.HeaderWidget {
      public PageHeaderWidget(AbstractOptionList list, Dim2i dim, Page page, ColorTheme theme) {
         this(list, dim, "◆ ", page.name().getString(), theme, () -> OptionListWidget.resetAllOptions(page));
      }

      PageHeaderWidget(AbstractOptionList list, Dim2i dim, String prefix, String title, ColorTheme theme, @Nullable Runnable resetAction) {
         super(list, dim, prefix + title, theme.theme, -1879048192, resetAction);
      }
   }

   private record SectionInfo(ModOptions modOptions, Page page, int startY, int endY, int scrollJumpTarget) {
   }
}
