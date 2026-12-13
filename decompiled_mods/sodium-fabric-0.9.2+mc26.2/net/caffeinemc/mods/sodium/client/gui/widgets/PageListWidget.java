package net.caffeinemc.mods.sodium.client.gui.widgets;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceMap;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.ExternalPage;
import net.caffeinemc.mods.sodium.client.config.structure.ModOptions;
import net.caffeinemc.mods.sodium.client.config.structure.OptionPage;
import net.caffeinemc.mods.sodium.client.config.structure.Page;
import net.caffeinemc.mods.sodium.client.gui.ColorTheme;
import net.caffeinemc.mods.sodium.client.gui.Layout;
import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.caffeinemc.mods.sodium.client.gui.options.control.AbstractScrollable;
import net.caffeinemc.mods.sodium.client.util.Dim2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class PageListWidget extends AbstractScrollable {
   private final VideoSettingsScreen parent;
   private PageListWidget.EntryWidget selected;
   private final Reference2ReferenceMap<Page, PageListWidget.PageEntryWidget<?>> pageToWidget = new Reference2ReferenceOpenHashMap();

   public PageListWidget(Dim2i position, VideoSettingsScreen parent) {
      super(position);
      this.parent = parent;
      this.rebuild();
   }

   private void rebuild() {
      int x = this.getX();
      int y = this.getY();
      int width = this.getWidth();
      int height = this.getHeight();
      this.clearChildren();
      this.scrollbar = this.addRenderableChild(new ScrollbarWidget(new Dim2i(this.getLimitX() - 7, y, 7, height), false, false));
      int entryHeight = Layout.entryHeight(this.font);
      int headerHeight = Layout.pageHeaderHeight(this.font);
      int listHeight = 0;

      for (ModOptions modOptions : ConfigManager.CONFIG.getModOptions()) {
         if (!modOptions.pages().isEmpty()) {
            ColorTheme theme = modOptions.theme();
            listHeight += 2;
            Dim2i headerDim = new Dim2i(x, y + listHeight, width, headerHeight);
            int modHeaderStart = headerDim.y();
            CenteredFlatWidget header = new PageListWidget.HeaderEntryWidget(headerDim, modOptions, theme);
            listHeight += headerHeight;
            this.addRenderableChild(header);
            UnmodifiableIterator var14 = modOptions.pages().iterator();

            while (var14.hasNext()) {
               Page page = (Page)var14.next();
               Dim2i widgetDim = new Dim2i(x, y + listHeight, width, entryHeight);
               int scrollTargetStart = widgetDim.y();
               if (modHeaderStart != -1) {
                  scrollTargetStart = modHeaderStart;
                  modHeaderStart = -1;
               }

               PageListWidget.PageEntryWidget<?> pageWidget;
               if (page instanceof OptionPage optionPage) {
                  pageWidget = new PageListWidget.OptionPageEntryWidget(widgetDim, optionPage, theme, scrollTargetStart);
               } else {
                  if (!(page instanceof ExternalPage externalPage)) {
                     throw new IllegalStateException("Unknown page type: " + page.getClass());
                  }

                  pageWidget = new PageListWidget.ExternalPageEntryWidget(widgetDim, externalPage, theme, scrollTargetStart);
               }

               this.pageToWidget.put(page, pageWidget);
               listHeight += entryHeight;
               this.addRenderableChild(pageWidget);
            }
         }
      }

      this.scrollbar.setScrollbarContext(listHeight + 5);
   }

   @Override
   public void extractRenderState(@NonNull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      renderBackgroundGradient(graphics, this.getX(), this.getY(), this.getLimitX(), this.getLimitY());
      graphics.enableScissor(this.getX(), this.getY(), this.getLimitX(), this.getLimitY());
      super.extractRenderState(graphics, mouseX, mouseY, delta);
      graphics.disableScissor();
   }

   public static void renderBackgroundGradient(GuiGraphicsExtractor graphics, int x1, int y1, int x2, int y2) {
      graphics.fillGradient(x1, y1, x2, y2, 1073741824, -1879048192);
   }

   private void switchSelectedWidget(PageListWidget.EntryWidget widget) {
      if (widget != this.selected) {
         if (this.selected != null) {
            this.selected.setSelected(false);
         }

         this.selected = widget;
         this.selected.setSelected(true);
      }

      int widgetTop = this.selected.getScrollTargetStart();
      int widgetBottom = widgetTop + this.selected.getHeight();
      int viewTop = this.getY() + this.scrollbar.getScrollAmount();
      int viewBottom = viewTop + this.getHeight();
      if (widgetTop < viewTop) {
         this.scrollbar.scrollTo(widgetTop - this.getY());
      } else if (widgetBottom > viewBottom) {
         this.scrollbar.scrollTo(widgetBottom - this.getY() - this.getHeight());
      }
   }

   public void switchSelected(Page page) {
      this.switchSelectedWidget((PageListWidget.EntryWidget)this.pageToWidget.get(page));
   }

   private abstract class ClickableEntryWidget extends PageListWidget.EntryWidget {
      ClickableEntryWidget(Dim2i dim, Component label, boolean isSelectable, ColorTheme theme) {
         super(dim, label, isSelectable, theme);
      }

      ClickableEntryWidget(Dim2i dim, Component label, Component subtitle, boolean isSelectable, ColorTheme theme) {
         super(dim, label, subtitle, isSelectable, theme);
      }

      @Override
      public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
         super.extractRenderState(graphics, mouseX, mouseY, delta);
         if (this.isHovered()) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
         }
      }
   }

   private abstract class EntryWidget extends CenteredFlatWidget {
      EntryWidget(Dim2i dim, Component label, boolean isSelectable, ColorTheme theme) {
         super(dim, label, isSelectable, theme);
      }

      EntryWidget(Dim2i dim, Component label, Component subtitle, boolean isSelectable, ColorTheme theme) {
         super(dim, label, subtitle, isSelectable, theme);
      }

      public int getScrollTargetStart() {
         return super.getY();
      }

      @Override
      public int getY() {
         return super.getY() - PageListWidget.this.scrollbar.getScrollAmount();
      }
   }

   private class ExternalPageEntryWidget extends PageListWidget.PageEntryWidget<ExternalPage> {
      ExternalPageEntryWidget(Dim2i dim, ExternalPage page, ColorTheme theme, int scrollTargetStart) {
         super(dim, page, Component.literal("▶ ").append(page.name()), theme, scrollTargetStart);
      }

      @Override
      void onAction() {
         this.page.currentScreenConsumer().accept(PageListWidget.this.parent);
      }
   }

   private class HeaderEntryWidget extends PageListWidget.ClickableEntryWidget {
      private final ModOptions modOptions;
      private final Identifier icon;
      private final boolean iconMonochrome;

      HeaderEntryWidget(Dim2i dim, ModOptions modOptions, ColorTheme theme) {
         super(dim, Component.literal(modOptions.name()), Component.literal(modOptions.version()), false, theme);
         this.modOptions = modOptions;
         this.icon = modOptions.icon();
         this.iconMonochrome = modOptions.iconMonochrome();
      }

      @Override
      protected int renderIcon(GuiGraphicsExtractor graphics, int textColor) {
         return this.icon == null
            ? super.renderIcon(graphics, textColor)
            : VideoSettingsScreen.renderIconWithSpacing(graphics, this.icon, textColor, this.iconMonochrome, this.getX(), this.getY(), this.getHeight(), 4);
      }

      @Override
      void onAction() {
         ImmutableList<Page> pages = this.modOptions.pages();
         if (!pages.isEmpty()) {
            Page firstPage = (Page)pages.getFirst();
            PageListWidget.PageEntryWidget<?> firstPageWidget = (PageListWidget.PageEntryWidget<?>)PageListWidget.this.pageToWidget.get(firstPage);
            if (firstPageWidget != null) {
               PageListWidget.this.switchSelectedWidget(firstPageWidget);
            }

            PageListWidget.this.parent.jumpToPage(firstPage);
         }
      }
   }

   private class OptionPageEntryWidget extends PageListWidget.PageEntryWidget<Page> {
      OptionPageEntryWidget(Dim2i dim, Page page, ColorTheme theme, int scrollTargetStart) {
         super(dim, page, page.name(), theme, scrollTargetStart);
      }

      @Override
      public int getScrollTargetStart() {
         return this.scrollTargetStart;
      }

      @Override
      void onAction() {
         PageListWidget.this.switchSelectedWidget(this);
         PageListWidget.this.parent.jumpToPage(this.page);
      }
   }

   private abstract class PageEntryWidget<P extends Page> extends PageListWidget.ClickableEntryWidget {
      final P page;
      final int scrollTargetStart;

      PageEntryWidget(Dim2i dim, P page, Component label, ColorTheme theme, int scrollTargetStart) {
         super(dim, label, true, theme);
         this.page = page;
         this.scrollTargetStart = scrollTargetStart;
      }
   }
}
