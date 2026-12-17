package me.shedaniel.clothconfig2.gui.entries;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import me.shedaniel.clothconfig2.CCTextures;
import me.shedaniel.clothconfig2.api.AbstractConfigEntry;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.api.ReferenceProvider;
import me.shedaniel.clothconfig2.api.Expandable;
import me.shedaniel.math.Rectangle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

public class SubCategoryListEntry extends TooltipListEntry<List<AbstractConfigListEntry>> implements Expandable {
   private final List<AbstractConfigListEntry> entries;
   private final SubCategoryListEntry.CategoryLabelWidget widget;
   private final List<Object> children;
   private boolean expanded;

   @Deprecated
   public SubCategoryListEntry(Component categoryName, List<AbstractConfigListEntry> entries, boolean defaultExpanded) {
      super(categoryName, null);
      this.entries = entries;
      this.expanded = defaultExpanded;
      this.widget = new SubCategoryListEntry.CategoryLabelWidget();
      this.children = Lists.newArrayList(new Object[]{this.widget});
      this.children.addAll(entries);
      this.setReferenceProviderEntries((List<ReferenceProvider<?>>)(List<?>)entries);
   }

   @Override
   public Iterator<String> getSearchTags() {
      return Iterators.concat(super.getSearchTags(), Iterators.concat(this.entries.stream().map(entry -> (Iterator<String>)entry.getSearchTags()).iterator()));
   }

   @Override
   public boolean isExpanded() {
      return this.expanded && this.isEnabled();
   }

   @Override
   public void setExpanded(boolean expanded) {
      this.expanded = expanded;
   }

   @Override
   public boolean isRequiresRestart() {
      for (AbstractConfigListEntry entry : this.entries) {
         if (entry.isRequiresRestart()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void setRequiresRestart(boolean requiresRestart) {
   }

   public Component getCategoryName() {
      return this.getFieldName();
   }

   public List<AbstractConfigListEntry> getValue() {
      return this.entries;
   }

   public List<AbstractConfigListEntry> filteredEntries() {
      return new AbstractList<AbstractConfigListEntry>() {
         @Override
         public Iterator<AbstractConfigListEntry> iterator() {
            return Iterators.filter(
               SubCategoryListEntry.this.entries.iterator(),
               entry -> entry.isDisplayed()
                  && SubCategoryListEntry.this.getConfigScreen() != null
                  && SubCategoryListEntry.this.getConfigScreen().matchesSearch(entry.getSearchTags())
            );
         }

         public AbstractConfigListEntry get(int index) {
            return (AbstractConfigListEntry)Iterators.get(this.iterator(), index);
         }

         @Override
         public int size() {
            return Iterators.size(this.iterator());
         }
      };
   }

   @Override
   public Optional<List<AbstractConfigListEntry>> getDefaultValue() {
      return Optional.empty();
   }

   @Override
   public void extractRenderState(
      GuiGraphicsExtractor graphics, int index, int y, int x, int entryWidth, int entryHeight, int mouseX, int mouseY, boolean isHovered, float delta
   ) {
      super.extractRenderState(graphics, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
      boolean insideWidget = this.widget.rectangle.contains(mouseX, mouseY);
      graphics.blit(
         RenderPipelines.GUI_TEXTURED,
         CCTextures.CONFIG,
         x - 15,
         y + 5,
         24.0F,
         (this.isEnabled() ? (insideWidget ? 18 : 0) : 36) + (this.isExpanded() ? 9 : 0),
         9,
         9,
         256,
         256
      );
      graphics.text(Minecraft.getInstance().font, this.getDisplayedFieldName().getVisualOrderText(), x, y + 6, insideWidget ? -1638890 : -1);

      for (AbstractConfigListEntry entry : this.entries) {
         entry.setParent(this.getParent());
         entry.setScreen(this.getConfigScreen());
      }

      if (this.isExpanded()) {
         int yy = y + 24;

         for (AbstractConfigListEntry<?> entry : this.filteredEntries()) {
            entry.setBounds(new Rectangle(x + 14, yy, entryWidth - 14, entry.getItemHeight()));
            entry.extractRenderState(
               graphics, -1, yy, x + 14, entryWidth - 14, entry.getItemHeight(), mouseX, mouseY, isHovered && this.getFocused() == entry, delta
            );
            yy += entry.getItemHeight();
         }
      } else {
         for (AbstractConfigListEntry entry : this.entries) {
            entry.setBounds(new Rectangle());
         }
      }
   }

   @Override
   public void tick() {
      super.tick();

      for (AbstractConfigListEntry entry : this.entries) {
         entry.tick();
      }
   }

   @Override
   public void updateSelected(boolean isSelected) {
      for (AbstractConfigListEntry entry : this.entries) {
         entry.updateSelected(
            this.isExpanded() && isSelected && this.getFocused() == entry && entry.isDisplayed() && this.getConfigScreen().matchesSearch(entry.getSearchTags())
         );
      }
   }

   @Override
   public void setFocused(@Nullable GuiEventListener guiEventListener) {
      super.setFocused(guiEventListener);
   }

   @Override
   public boolean isEdited() {
      for (AbstractConfigListEntry entry : this.entries) {
         if (entry.isEdited()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void lateRender(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
      if (this.isExpanded()) {
         for (AbstractConfigListEntry<?> entry : this.filteredEntries()) {
            entry.lateRender(graphics, mouseX, mouseY, delta);
         }
      }
   }

   @Override
   public int getMorePossibleHeight() {
      if (!this.isExpanded()) {
         return -1;
      }

      List<Integer> list = new ArrayList<>();
      int i = 24;

      for (AbstractConfigListEntry<?> entry : this.filteredEntries()) {
         i += entry.getItemHeight();
         if (entry.getMorePossibleHeight() >= 0) {
            list.add(i + entry.getMorePossibleHeight());
         }
      }

      list.add(i);
      return list.stream().max(Integer::compare).orElse(0) - this.getItemHeight();
   }

   @Override
   public Rectangle getEntryArea(int x, int y, int entryWidth, int entryHeight) {
      this.widget.rectangle.x = x - 15;
      this.widget.rectangle.y = y;
      this.widget.rectangle.width = entryWidth + 15;
      this.widget.rectangle.height = 24;
      return new Rectangle(this.getParent().left, y, this.getParent().right - this.getParent().left, 20);
   }

   @Override
   public int getItemHeight() {
      if (!this.isExpanded()) {
         return 24;
      }

      int i = 24;

      for (AbstractConfigListEntry<?> entry : this.filteredEntries()) {
         i += entry.getItemHeight();
      }

      return i;
   }

   @Override
   public int getInitialReferenceOffset() {
      return 24;
   }

   public List<? extends GuiEventListener> children() {
      return this.isExpanded() ? (List<? extends GuiEventListener>)(List<?>)this.children : Collections.singletonList(this.widget);
   }

   @Override
   public List<? extends NarratableEntry> narratables() {
      return this.isExpanded() ? (List<? extends NarratableEntry>)(List<?>)this.children : Collections.singletonList(this.widget);
   }

   @Override
   public void save() {
      this.entries.forEach(AbstractConfigEntry::save);
   }

   @Override
   public Optional<Component> getError() {
      Component error = null;

      for (AbstractConfigListEntry entry : this.entries) {
         Optional<Component> configError = entry.getConfigError();
         if (configError.isPresent()) {
            if (error != null) {
               return Optional.ofNullable(Component.translatable("text.cloth-config.multi_error"));
            }

            return configError;
         }
      }

      return Optional.ofNullable(error);
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      if (super.isMouseOver(mouseX, mouseY)) {
         return true;
      }

      if (this.isExpanded()) {
         for (AbstractConfigListEntry entry : this.entries) {
            if (entry.isMouseOver(mouseX, mouseY)) {
               return true;
            }
         }
      }

      return false;
   }

   public class CategoryLabelWidget implements GuiEventListener, NarratableEntry {
      private final Rectangle rectangle = new Rectangle();
      private boolean isHovered;

      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         if (SubCategoryListEntry.this.isEnabled() && this.rectangle.contains(event.x(), event.y())) {
            SubCategoryListEntry.this.setExpanded(!SubCategoryListEntry.this.expanded);
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return this.isHovered = true;
         } else {
            return this.isHovered = false;
         }
      }

      public void setFocused(boolean bl) {
      }

      public boolean isFocused() {
         return false;
      }

      public NarrationPriority narrationPriority() {
         return this.isHovered ? NarrationPriority.HOVERED : NarrationPriority.NONE;
      }

      public void updateNarration(NarrationElementOutput narrationElementOutput) {
         narrationElementOutput.add(NarratedElementType.TITLE, SubCategoryListEntry.this.getFieldName());
      }

      public boolean isMouseOver(double mouseX, double mouseY) {
         return this.rectangle.contains(mouseX, mouseY);
      }
   }
}
