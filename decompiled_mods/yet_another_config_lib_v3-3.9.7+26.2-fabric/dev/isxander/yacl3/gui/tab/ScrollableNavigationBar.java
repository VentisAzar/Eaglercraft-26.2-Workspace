package dev.isxander.yacl3.gui.tab;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import dev.isxander.yacl3.gui.render.ColorGradientRenderState;
import dev.isxander.yacl3.mixin.TabNavigationBarAccessor;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.TabButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.tabs.MenuTabBar;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.client.gui.components.tabs.TabManager;
import net.minecraft.client.gui.components.tabs.MenuTabBar.MenuTabButton;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ScrollableNavigationBar extends MenuTabBar {
   private static final int NAVBAR_MARGIN = 28;
   private static final Font font;
   private int scrollOffset;
   private int maxScrollOffset;
   private final TabNavigationBarAccessor accessor;

   public ScrollableNavigationBar(int width, TabManager tabManager, Iterable<? extends Tab> tabs) {
      ImmutableList<Tab> tabsList = ImmutableList.copyOf(tabs);
      ImmutableList<TabButton> tabButtonsList = ImmutableList.copyOf(tabsList.stream().map(tabx -> new MenuTabButton(tabManager, tabx, 0, 24)).toList());
      super(0, 0, width, 24, tabManager, tabButtonsList, tabsList);
      this.accessor = (TabNavigationBarAccessor)this;
      UnmodifiableIterator var6 = this.accessor.yacl$getTabButtons().iterator();

      while (var6.hasNext()) {
         TabButton tabButton = (TabButton)var6.next();
         if (tabButton.tab() instanceof TabExt tab) {
            tabButton.setTooltip(tab.getTooltip());
         }
      }
   }

   public void arrangeElements(int pWidth) {
      int width = pWidth;
      Layout layout = this.layout;
      ImmutableList<TabButton> tabButtons = this.accessor.yacl$getTabButtons();
      int noScrollWidth = width - 56;
      int allTabsWidth = 0;
      UnmodifiableIterator equalWidth = tabButtons.iterator();

      while (equalWidth.hasNext()) {
         TabButton tabButton = (TabButton)equalWidth.next();
         int buttonWidth = font.width(tabButton.getMessage()) + 20;
         allTabsWidth += buttonWidth;
         tabButton.setWidth(buttonWidth);
      }

      if (allTabsWidth < noScrollWidth) {
         int equalWidthx = noScrollWidth / tabButtons.size();
         List<TabButton> smallTabs = tabButtons.stream().filter(btn -> btn.getWidth() < equalWidth).toList();
         List<TabButton> bigTabs = tabButtons.stream().filter(btn -> btn.getWidth() >= equalWidth).toList();
         int leftoverWidth = noScrollWidth - bigTabs.stream().mapToInt(AbstractWidget::getWidth).sum();
         int equalWidthForSmallTabs = leftoverWidth / smallTabs.size();

         for (TabButton tabButton : smallTabs) {
            tabButton.setWidth(equalWidthForSmallTabs);
         }

         allTabsWidth = noScrollWidth;
      }

      layout.arrangeElements();
      layout.setY(0);
      this.scrollOffset = 0;
      layout.setX(Math.max((width - allTabsWidth) / 2, 28));
      this.maxScrollOffset = Math.max(0, allTabsWidth - noScrollWidth);
   }

   public void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
      graphics.pose().pushMatrix();
      super.extractWidgetRenderState(graphics, mouseX, mouseY, a);
      Layout layout = this.layout;
      int width = this.getWidth();
      if (this.scrollOffset < this.maxScrollOffset - 28) {
         int right = width;
         ColorGradientRenderState.createHorizontal(graphics, right - 40, layout.getY(), right, layout.getY() + layout.getHeight(), 0, -16777216)
            .submit(graphics);
         graphics.text(font, "→", right - 10, layout.getY() + (layout.getHeight() - 9) / 2, -1, false);
      }

      if (this.scrollOffset > 28) {
         ColorGradientRenderState.createHorizontal(graphics, 0, layout.getY(), 40, layout.getY() + layout.getHeight(), -16777216, 0).submit(graphics);
         graphics.text(font, "←", 5, layout.getY() + (layout.getHeight() - 9) / 2, -1, false);
      }

      graphics.pose().popMatrix();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
      this.setScrollOffset(this.scrollOffset - (int)(vertical * 15.0) - (int)(horizontal * 15.0));
      return true;
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseY <= 24.0;
   }

   public void setScrollOffset(int scrollOffset) {
      Layout layout = this.layout;
      layout.setX(layout.getX() + this.scrollOffset);
      this.scrollOffset = Mth.clamp(scrollOffset, 0, this.maxScrollOffset);
      layout.setX(layout.getX() - this.scrollOffset);
   }

   public int getScrollOffset() {
      return this.scrollOffset;
   }

   public void setFocused(@Nullable GuiEventListener child) {
      super.setFocused(child);
      if (child instanceof TabButton tabButton) {
         this.ensureVisible(tabButton);
      }
   }

   protected void ensureVisible(TabButton tabButton) {
      int width = this.getWidth();
      if (tabButton.getX() < 28) {
         this.setScrollOffset(this.scrollOffset - (28 - tabButton.getX()));
      } else if (tabButton.getX() + tabButton.getWidth() > width - 28) {
         this.setScrollOffset(this.scrollOffset + (tabButton.getX() + tabButton.getWidth() - (width - 28)));
      }
   }

   public void updateTabNames() {
      UnmodifiableIterator var1 = this.accessor.yacl$getTabButtons().iterator();

      while (var1.hasNext()) {
         TabButton tabButton = (TabButton)var1.next();
         tabButton.setMessage(tabButton.tab().getTabTitle());
      }
   }

   public ImmutableList<Tab> getTabs() {
      return this.accessor.yacl$getTabs();
   }

   public TabManager getTabManager() {
      return this.accessor.yacl$getTabManager();
   }

   static {
      font = Minecraft.getInstance().font;
   }
}
