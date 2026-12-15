package me.shedaniel.clothconfig2.gui.widget;

import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import me.shedaniel.clothconfig2.api.DisableableWidget;
import me.shedaniel.clothconfig2.api.HideableWidget;
import me.shedaniel.clothconfig2.api.Requirement;
import me.shedaniel.clothconfig2.api.TickableWidget;
import me.shedaniel.clothconfig2.api.scroll.ScrollingContainer;
import me.shedaniel.math.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.Screen.NarratableSearchResult;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

public abstract class DynamicEntryListWidget<E extends DynamicEntryListWidget.Entry<E>>
   extends AbstractContainerEventHandler
   implements Renderable,
   NarratableEntry {
   protected static final int DRAG_OUTSIDE = -2;
   protected final Minecraft client;
   private final List<E> entries = new DynamicEntryListWidget.Entries();
   private float totalTicks = 1.0F;
   private List<E> visibleEntries = Collections.emptyList();
   public int width;
   public int height;
   public int top;
   public int bottom;
   public int right;
   public int left;
   protected boolean verticallyCenter = true;
   protected int yDrag = -2;
   protected boolean selectionVisible = true;
   protected boolean renderSelection;
   protected int headerHeight;
   protected double scroll;
   protected boolean scrolling;
   @Nullable
   protected E hoveredItem;
   protected E selectedItem;
   @Nullable
   protected Identifier backgroundLocation;

   public DynamicEntryListWidget(Minecraft client, int width, int height, int top, int bottom, @Nullable Identifier backgroundLocation) {
      this.client = client;
      this.width = width;
      this.height = height;
      this.top = top;
      this.bottom = bottom;
      this.left = 0;
      this.right = width;
      this.backgroundLocation = backgroundLocation;
   }

   @Experimental
   public List<E> visibleChildren() {
      return this.visibleEntries;
   }

   private void updateVisibleChildren() {
      this.visibleEntries = this.children().stream().filter(HideableWidget::isDisplayed).toList();
   }

   public void setRenderSelection(boolean boolean_1) {
      this.selectionVisible = boolean_1;
   }

   protected void setRenderHeader(boolean boolean_1, int headerHeight) {
      this.renderSelection = boolean_1;
      this.headerHeight = headerHeight;
      if (!boolean_1) {
         this.headerHeight = 0;
      }
   }

   public NarrationPriority narrationPriority() {
      if (this.isFocused()) {
         return NarrationPriority.FOCUSED;
      } else {
         return this.hoveredItem != null ? NarrationPriority.HOVERED : NarrationPriority.NONE;
      }
   }

   public void updateNarration(NarrationElementOutput narrationElementOutput) {
      E entry = this.hoveredItem;
      if (entry != null) {
         entry.updateNarration(narrationElementOutput.nest());
         this.narrateListElementPosition(narrationElementOutput, entry);
      } else {
         E entry2 = this.getFocused();
         if (entry2 != null) {
            entry2.updateNarration(narrationElementOutput.nest());
            this.narrateListElementPosition(narrationElementOutput, entry2);
         }
      }

      narrationElementOutput.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage"));
   }

   protected void narrateListElementPosition(NarrationElementOutput narrationElementOutput, E entry) {
      List<E> list = this.visibleChildren();
      if (list.size() > 1) {
         int i = list.indexOf(entry);
         if (i != -1) {
            narrationElementOutput.add(NarratedElementType.POSITION, Component.translatable("narrator.position.list", new Object[]{i + 1, list.size()}));
         }
      }
   }

   public int getItemWidth() {
      return 220;
   }

   public E getSelectedItem() {
      return this.selectedItem;
   }

   public void selectItem(E item) {
      this.selectedItem = item;
   }

   public E getFocused() {
      return (E)super.getFocused();
   }

   public List<E> children() {
      return this.entries;
   }

   protected final void clearItems() {
      this.children().clear();
   }

   protected E getItem(int index) {
      return this.visibleChildren().get(index);
   }

   protected int addItem(E item) {
      this.children().add(item);
      return this.children().size() - 1;
   }

   protected int getItemCount() {
      return this.visibleChildren().size();
   }

   protected boolean isSelected(int index) {
      return Objects.equals(this.getSelectedItem(), this.getItem(index));
   }

   protected final E getItemAtPosition(double mouseX, double mouseY) {
      int listMiddleX = this.left + this.width / 2;
      int minX = listMiddleX - this.getItemWidth() / 2;
      int maxX = listMiddleX + this.getItemWidth() / 2;
      int currentY = Mth.floor(mouseY - this.top) - this.headerHeight + (int)this.getScroll() - 4;
      if (this.getScrollbarPosition() <= mouseX) {
         return null;
      }

      if (mouseX < minX) {
         return null;
      }

      if (mouseX > maxX) {
         return null;
      }

      if (currentY < 0) {
         return null;
      }

      E itemAtPosition = null;
      int itemY = 0;

      for (E item : this.visibleChildren()) {
         itemY += item.getItemHeight();
         if (itemY > currentY) {
            itemAtPosition = item;
            break;
         }
      }

      return itemAtPosition;
   }

   public void updateSize(int width, int height, int top, int bottom) {
      this.width = width;
      this.height = height;
      this.top = top;
      this.bottom = bottom;
      this.left = 0;
      this.right = width;
   }

   public void setLeftPos(int left) {
      this.left = left;
      this.right = left + this.width;
   }

   protected int getMaxScrollPosition() {
      List<Integer> list = new ArrayList<>();
      int i = this.headerHeight;

      for (E entry : this.visibleChildren()) {
         i += entry.getItemHeight();
         if (entry.getMorePossibleHeight() >= 0) {
            list.add(i + entry.getMorePossibleHeight());
         }
      }

      list.add(i);
      return list.stream().max(Integer::compare).orElse(0);
   }

   protected void clickedHeader(int int_1, int int_2) {
   }

   public void tickList() {
      this.updateVisibleChildren();

      for (E child : this.children()) {
         child.tick();
      }
   }

   protected void renderHeader(GuiGraphicsExtractor graphics, int rowLeft, int startY) {
   }

   protected void drawBackground() {
   }

   protected void renderDecorations(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
   }

   @Deprecated
   protected void renderBackBackground(GuiGraphicsExtractor graphics) {
      graphics.blit(
         RenderPipelines.GUI_TEXTURED,
         Objects.requireNonNullElse(this.backgroundLocation, Screen.MENU_BACKGROUND),
         this.left,
         this.top,
         this.right,
         this.bottom,
         this.width,
         this.bottom - this.top,
         this.width,
         this.bottom - this.top,
         32,
         32,
         -14671840
      );
   }

   public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      this.totalTicks += delta;
      if (this.totalTicks >= 1.0F) {
         this.totalTicks %= 1.0F;
         this.tickList();
      }

      this.drawBackground();
      int scrollbarPosition = this.getScrollbarPosition();
      int int_4 = scrollbarPosition + 6;
      this.renderBackBackground(graphics);
      int rowLeft = this.getRowLeft();
      int startY = this.top + 4 - (int)this.getScroll();
      if (this.renderSelection) {
         this.renderHeader(graphics, rowLeft, startY);
      }

      graphics.enableScissor(this.left, this.top, this.left + this.width, this.bottom);
      this.renderList(graphics, rowLeft, startY, mouseX, mouseY, delta);
      graphics.disableScissor();
      this.renderHoleBackground(graphics, 0, this.top, 255, 255);
      this.renderHoleBackground(graphics, this.bottom, this.height, 255, 255);
      graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.HEADER_SEPARATOR, this.left, this.top - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
      graphics.blit(RenderPipelines.GUI_TEXTURED, Screen.FOOTER_SEPARATOR, this.left, this.bottom, 0.0F, 0.0F, this.width, 2, 32, 2);
      int maxScroll = this.getMaxScroll();
      this.renderScrollBar(graphics, maxScroll, scrollbarPosition, int_4);
      this.renderDecorations(graphics, mouseX, mouseY);
   }

   protected void renderScrollBar(GuiGraphicsExtractor graphics, int maxScroll, int scrollbarPositionMinX, int scrollbarPositionMaxX) {
      if (maxScroll > 0) {
         int height = (this.bottom - this.top) * (this.bottom - this.top) / this.getMaxScrollPosition();
         height = Mth.clamp(height, 32, this.bottom - this.top - 8);
         int minY = (int)this.getScroll() * (this.bottom - this.top - height) / maxScroll + this.top;
         if (minY < this.top) {
            minY = this.top;
         }

         graphics.blitSprite(
            RenderPipelines.GUI_TEXTURED,
            ScrollingContainer.SCROLLER_BACKGROUND_SPRITE,
            scrollbarPositionMinX,
            this.top,
            scrollbarPositionMaxX - scrollbarPositionMinX,
            this.bottom - this.top
         );
         graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ScrollingContainer.SCROLLER_SPRITE, scrollbarPositionMinX, minY, 6, height);
      }
   }

   protected void centerScrollOn(E item) {
      List<E> children = this.visibleChildren();
      double halfway = (this.bottom - this.top) / -2.0;
      int itemIndex = children.indexOf(item);
      int i = 0;

      for (E elm : children) {
         if (i++ >= itemIndex) {
            break;
         }

         halfway += elm.getItemHeight();
      }

      this.capYPosition(halfway);
   }

   protected void ensureVisible(E item) {
      this.ensureVisible((int)this.getScroll() - this.top - this.headerHeight - 4 + this.getRowTop(this.visibleChildren().indexOf(item)), item.getItemHeight());
   }

   public void ensureVisible(int rowTop, int itemHeight) {
      int rowBottom = rowTop + itemHeight;
      double scroll = this.getScroll();
      if (rowTop < scroll) {
         this.capYPosition(rowTop);
      } else if (rowBottom > scroll + this.height) {
         this.capYPosition(rowBottom);
      }
   }

   protected void scroll(int int_1) {
      this.capYPosition(this.getScroll() + int_1);
      this.yDrag = -2;
   }

   public double getScroll() {
      return this.scroll;
   }

   public void capYPosition(double double_1) {
      this.scroll = Mth.clamp(double_1, 0.0, this.getMaxScroll());
   }

   protected int getMaxScroll() {
      return Math.max(0, this.getMaxScrollPosition() - (this.bottom - this.top - 4));
   }

   public int getScrollBottom() {
      return (int)this.getScroll() - this.height - this.headerHeight;
   }

   protected void updateScrollingState(double double_1, double double_2, int int_1) {
      this.scrolling = int_1 == 0 && double_1 >= this.getScrollbarPosition() && double_1 < this.getScrollbarPosition() + 6;
   }

   protected int getScrollbarPosition() {
      return this.width / 2 + 124;
   }

   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      this.updateScrollingState(event.x(), event.y(), event.button());
      if (!this.isMouseOver(event.x(), event.y())) {
         return false;
      }

      E item = this.getItemAtPosition(event.x(), event.y());
      if (item != null) {
         if (item.mouseClicked(event, doubleClick)) {
            this.setFocused(item);
            this.setDragging(true);
            return true;
         }
      } else if (event.button() == 0) {
         this.clickedHeader((int)(event.x() - (this.left + this.width / 2 - this.getItemWidth() / 2)), (int)(event.y() - this.top) + (int)this.getScroll() - 4);
         return true;
      }

      return this.scrolling;
   }

   public ScreenRectangle getRectangle() {
      return new ScreenRectangle(this.left, this.top, this.right - this.left, this.bottom - this.top);
   }

   public void setFocused(@Nullable GuiEventListener guiEventListener) {
      super.setFocused(guiEventListener);
      int i = this.entries.indexOf(guiEventListener);
      if (i >= 0) {
         E entry = this.entries.get(i);
         this.selectItem(entry);
         if (this.client.getLastInputType().isKeyboard()) {
            this.ensureVisible(entry);
         }
      }
   }

   @Nullable
   protected E nextEntry(ScreenDirection screenDirection) {
      return this.nextEntry(screenDirection, entry -> true);
   }

   @Nullable
   protected E nextEntry(ScreenDirection screenDirection, Predicate<E> predicate) {
      return this.nextEntry(screenDirection, predicate, this.getSelectedItem());
   }

   @Nullable
   protected E nextEntry(ScreenDirection screenDirection, Predicate<E> predicate, @Nullable E entry) {
      int var10000 = switch (screenDirection) {
         case RIGHT, LEFT -> 0;
         case UP -> -1;
         case DOWN -> 1;
         default -> throw new MatchException(null, null);
      };
      if (!this.children().isEmpty() && var10000 != 0) {
         int j;
         if (entry == null) {
            j = var10000 > 0 ? 0 : this.children().size() - 1;
         } else {
            j = this.children().indexOf(entry) + var10000;
         }

         for (int k = j; k >= 0 && k < this.entries.size(); k += var10000) {
            E entry2 = this.entries.get(k);
            if (predicate.test(entry2)) {
               return entry2;
            }
         }
      }

      return null;
   }

   public boolean mouseReleased(MouseButtonEvent event) {
      if (this.getFocused() != null) {
         this.getFocused().mouseReleased(event);
      }

      return false;
   }

   public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
      if (super.mouseDragged(event, deltaX, deltaY)) {
         return true;
      }

      if (event.button() == 0 && this.scrolling) {
         if (event.y() < this.top) {
            this.capYPosition(0.0);
         } else if (event.y() > this.bottom) {
            this.capYPosition(this.getMaxScroll());
         } else {
            double double_5 = Math.max(1, this.getMaxScroll());
            int int_2 = this.bottom - this.top;
            int int_3 = Mth.clamp((int)((float)(int_2 * int_2) / this.getMaxScrollPosition()), 32, int_2 - 8);
            double double_6 = Math.max(1.0, double_5 / (int_2 - int_3));
            this.capYPosition(this.getScroll() + deltaY * double_6);
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean mouseScrolled(double double_1, double double_2, double amountX, double amountY) {
      for (E entry : this.visibleChildren()) {
         if (entry.mouseScrolled(double_1, double_2, amountX, amountY)) {
            return true;
         }
      }

      this.capYPosition(this.getScroll() - amountY * (this.getMaxScroll() / this.getItemCount()) / 2.0);
      return amountY != 0.0;
   }

   public boolean keyPressed(KeyEvent keyEvent) {
      if (super.keyPressed(keyEvent)) {
         return true;
      } else if (keyEvent.key() == 264) {
         this.moveSelection(1);
         return true;
      } else if (keyEvent.key() == 265) {
         this.moveSelection(-1);
         return true;
      } else {
         return false;
      }
   }

   protected void moveSelection(int shift) {
      List<E> children = this.visibleChildren();
      if (!children.isEmpty()) {
         int selected = children.indexOf(this.getSelectedItem());
         int index = Mth.clamp(selected + shift, 0, this.getItemCount() - 1);
         E item = this.getItem(index);
         this.selectItem(item);
         this.ensureVisible(item);
      }
   }

   public boolean isMouseOver(double double_1, double double_2) {
      return double_2 >= this.top && double_2 <= this.bottom && double_1 >= this.left && double_1 <= this.right;
   }

   protected void renderList(GuiGraphicsExtractor graphics, int startX, int startY, int mouseX, int mouseY, float delta) {
      this.hoveredItem = this.isMouseOver(mouseX, mouseY) ? this.getItemAtPosition(mouseX, mouseY) : null;
      int heights = 0;
      int renderIndex = 0;

      for (E item : this.visibleChildren()) {
         int itemY = startY + this.headerHeight + heights;
         int itemHeight = item.getItemHeight() - 4;
         int itemWidth = this.getItemWidth();
         boolean itemHovered = Objects.equals(this.hoveredItem, item);
         if (this.selectionVisible && Objects.equals(this.selectedItem, item)) {
            int itemMinX = this.left + (this.width - itemWidth) / 2;
            int itemMaxX = this.left + (this.width + itemWidth) / 2;
            graphics.fill(itemMinX, itemY - 2, itemMaxX, itemY + itemHeight + 2, this.isFocused() ? -1 : -8355712);
            graphics.fill(itemMinX + 1, itemY - 1, itemMaxX - 1, itemY + itemHeight + 1, -16777216);
         }

         int y = this.getRowTop(renderIndex);
         int x = this.getRowLeft();
         this.renderItem(graphics, item, renderIndex, y, x, itemWidth, itemHeight, mouseX, mouseY, itemHovered, delta);
         heights += item.getItemHeight();
         renderIndex++;
      }
   }

   protected void renderItem(
      GuiGraphicsExtractor graphics, E item, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isSelected, float delta
   ) {
      item.setBounds(new Rectangle(x, y, entryWidth, entryHeight));
      item.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isSelected, delta);
   }

   protected int getRowLeft() {
      return this.left + this.width / 2 - this.getItemWidth() / 2 + 2;
   }

   public int getRowTop(int index) {
      int top = this.top + 4 - (int)this.getScroll() + this.headerHeight;
      int i = 0;

      for (E item : this.visibleChildren()) {
         if (index <= i++) {
            break;
         }

         top += item.getItemHeight();
      }

      return top;
   }

   public boolean isFocused() {
      return false;
   }

   protected void renderHoleBackground(GuiGraphicsExtractor graphics, int y1, int y2, int alpha1, int alpha2) {
      if (this.backgroundLocation != null) {
         graphics.blit(
            RenderPipelines.GUI_TEXTURED, this.backgroundLocation, this.left, y1, this.right, y2, this.width, y2 - y1, this.width, y2 - y1, 32, 32, -12566464
         );
      }
   }

   protected E remove(int index) {
      E item = this.getItem(index);
      return this.removeEntry(item) ? item : null;
   }

   protected boolean removeEntry(E entry) {
      boolean removed = this.children().remove(entry);
      if (removed && entry == this.getSelectedItem()) {
         this.selectItem(null);
      }

      return removed;
   }

   class Entries extends AbstractList<E> {
      private final ArrayList<E> items = Lists.newArrayList();

      private Entries() {
      }

      @Override
      public void clear() {
         this.items.clear();
      }

      public E get(int int_1) {
         return this.items.get(int_1);
      }

      @Override
      public int size() {
         return this.items.size();
      }

      public E set(int int_1, E itemListWidget$Item_1) {
         E itemListWidget$Item_2 = this.items.set(int_1, itemListWidget$Item_1);
         itemListWidget$Item_1.parent = DynamicEntryListWidget.this;
         return itemListWidget$Item_2;
      }

      public void add(int int_1, E itemListWidget$Item_1) {
         this.items.add(int_1, itemListWidget$Item_1);
         itemListWidget$Item_1.parent = DynamicEntryListWidget.this;
      }

      public E remove(int int_1) {
         return this.items.remove(int_1);
      }
   }

   public abstract static class Entry<E extends DynamicEntryListWidget.Entry<E>> implements GuiEventListener, TickableWidget, HideableWidget, DisableableWidget {
      @Deprecated
      DynamicEntryListWidget<E> parent;
      @Deprecated
      final Rectangle bounds = new Rectangle();
      @Nullable
      private NarratableEntry lastNarratable;
      @Nullable
      protected Requirement enableRequirement = null;
      @Nullable
      protected Requirement displayRequirement = null;
      protected boolean enabled = true;
      protected boolean displayed = true;

      public abstract void extractRenderState(
         GuiGraphicsExtractor var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, boolean var9, float var10
      );

      public boolean isMouseOver(double double_1, double double_2) {
         return this.bounds.contains(double_1, double_2);
      }

      public DynamicEntryListWidget<E> getParent() {
         return this.parent;
      }

      public void setParent(DynamicEntryListWidget<E> parent) {
         this.parent = parent;
      }

      @Deprecated
      public void setBounds(Rectangle bounds) {
         this.bounds.setBounds(bounds);
      }

      @Override
      public boolean isEnabled() {
         return this.isDisplayed() && this.enabled;
      }

      @Override
      public boolean isDisplayed() {
         return this.displayed;
      }

      @Override
      public void setRequirement(@Nullable Requirement requirement) {
         this.enableRequirement = requirement;
      }

      @Nullable
      @Override
      public Requirement getRequirement() {
         return this.enableRequirement;
      }

      @Override
      public void setDisplayRequirement(@Nullable Requirement requirement) {
         this.displayRequirement = requirement;
      }

      @Nullable
      @Override
      public Requirement getDisplayRequirement() {
         return this.displayRequirement;
      }

      public abstract int getItemHeight();

      @Deprecated
      public int getMorePossibleHeight() {
         return -1;
      }

      public abstract List<? extends NarratableEntry> narratables();

      @Override
      public void tick() {
         this.enabled = this.getRequirement() == null || this.getRequirement().check();
         this.displayed = this.getDisplayRequirement() == null || this.getDisplayRequirement().check();
      }

      void updateNarration(NarrationElementOutput narrationElementOutput) {
         List<? extends NarratableEntry> list = this.narratables();
         NarratableSearchResult narratableSearchResult = Screen.findNarratableWidget(list, this.lastNarratable);
         if (narratableSearchResult != null) {
            if (narratableSearchResult.priority().isTerminal()) {
               this.lastNarratable = narratableSearchResult.entry();
            }

            if (list.size() > 1) {
               narrationElementOutput.add(
                  NarratedElementType.POSITION,
                  Component.translatable("narrator.position.object_list", new Object[]{narratableSearchResult.index() + 1, list.size()})
               );
               if (narratableSearchResult.priority() == NarrationPriority.FOCUSED) {
                  narrationElementOutput.add(NarratedElementType.USAGE, Component.translatable("narration.component_list.usage"));
               }
            }

            narratableSearchResult.entry().updateNarration(narrationElementOutput.nest());
         }
      }
   }

   public static final class SmoothScrollingSettings {
      public static final double CLAMP_EXTENSION = 200.0;

      private SmoothScrollingSettings() {
      }
   }
}
